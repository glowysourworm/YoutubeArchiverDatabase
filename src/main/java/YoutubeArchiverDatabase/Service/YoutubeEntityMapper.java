package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.UtilityModel.YoutubeDownloader.VideoMetadata.Comments;
import YoutubeArchiverDatabase.Utility.UtilityModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

import java.time.Instant;
import java.time.LocalTime;

/// Maps types to <-> from YoutubeArchiverDatabase entities
public class YoutubeEntityMapper
{
    /// Creates channel based on minimum requirements for putting it into the database
    /// @param channelId String ID of the channel (SHOULD NOT BE THE @Channel ID)
    /// @param apiCreated Created using the Google API
    /// @return A local entity for storage
    public static YoutubeChannel CreateNew(String channelId, boolean apiCreated) throws IllegalArgumentException
    {
        if (channelId == null || channelId.isEmpty())
            throw new IllegalArgumentException("channelId cannot be null or empty");

        var result = new YoutubeChannel();

        // Required
        result.SetId(channelId);
        result.setApiCreated(apiCreated);
        result.setDateCreated(Instant.now());
        result.setDateModified(Instant.now());

        // Nullable
        result.setDateDeleted(null);
        result.setDescription(null);
        result.setFollowerCount(null);
        result.setImageURL(null);
        result.setName(null);
        result.setVerified(null);

        // HASH VALUE:  This must be set last using the calculator!
        result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

        return result;
    }

    /// Creates channel based on minimum requirements for putting it into the database
    /// @param metadata Metadata of the channel returned from a video download via yt-dlp
    /// @return A local entity for storage
    public static YoutubeChannel Map(YoutubeVideoMetadata metadata) throws IllegalArgumentException
    {
        var result = new YoutubeChannel();

        // Required
        result.SetId(metadata.channelId);
        result.setApiCreated(false);
        result.setDateCreated(Instant.now());
        result.setDateModified(Instant.now());

        // Nullable
        result.setDateDeleted(null);
        result.setDescription(null);
        result.setFollowerCount(metadata.channelFollowerCount);
        result.setImageURL(null);
        result.setName(metadata.channel);
        result.setVerified(metadata.channelIsVerified);

        // HASH VALUE:  This must be set last using the calculator!
        result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

        return result;
    }

    /// Creates a YoutubeVideo entity from the yt-dlp metadata file (.info.json) contents
    /// @param channel Valid YoutubeChannel entity (for storage)
    /// @param metadata Metadata entity containing the contents of the result file
    /// @return A local entity for storage
    public static YoutubeVideo Map(YoutubeChannel channel, YoutubeVideoMetadata metadata)
    {
        if (metadata.id == null || metadata.id.isEmpty())
            throw new IllegalArgumentException("channelId cannot be null or empty");

        var result = new YoutubeVideo();

        // Required
        result.SetId(metadata.id);                                                      // Primary Key
        result.setApiCreated(false);
        result.setChannel(channel);
        result.setDateCreated(Instant.now());
        result.setDateModified(Instant.now());

        // Nullable
        result.setDateDeleted(null);
        result.setImageURL(metadata.thumbnail);
        result.setDateModified(null);
        result.setTitle(metadata.title);

        // HASH VALUE:  This must be set last using the calculator!
        result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

        return result;
    }

    /// Maps a YoutubeVideo entity + yt-dlp downloader metadata into a new YoutubeVideoExtension entity. There
    /// should be one of these per YoutubeVideo.
    /// @param video YoutubeVideo entity (valid)
    /// @param metadata yt-dlp metadata result
    /// @param fileName Name of file inside of the destination folder (with extension)
    /// @param downloadIncluded Set to true if there was a download included for this entity
    /// @param downloadAudioOnly Set to true if the download was audio only
    /// @return YoutubeVideoExtension ready for insertion into the database
    public static YoutubeVideoExtension Map(YoutubeVideo video,
                                            YoutubeVideoMetadata metadata,
                                            String fileName,
                                            boolean downloadIncluded,
                                            boolean downloadAudioOnly)
    {
        try
        {
            var result = new  YoutubeVideoExtension();

            result.setCommentCount(metadata.commentCount);
            result.setDescription(metadata.description);
            result.setDuration(LocalTime.ofSecondOfDay(metadata.duration));  // Duration was in seconds
            result.setFileName(fileName);
            result.setFormatExtension(metadata.ext);
            result.setFullTitle(metadata.fulltitle);
            result.setIsAudioOnlyDownload(downloadAudioOnly);
            result.setIsDownloaded(downloadIncluded);
            result.setIsLive(metadata.isLive);
            result.setLikeCount(metadata.likeCount);
            result.setVideoId(video.GetId());                                       // Primary (Foreign) Key
            result.setViewCount(metadata.viewCount);
            result.setWasLive(metadata.wasLive);

            // TODO: This was required. I'd rather use the id's directly than the related entity
            result.setYoutubevideo(video);

            return result;
        }
        catch ( Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error converting metadata timestamp to local time"));
        }

        return null;
    }

    /// Maps the comment data to the final YoutubeComment entity
    /// @param comment Input comment from yt-dlp
    /// @param parent YoutubeComment that was the parent (NULLABLE)
    /// @param channel YoutubeChannel related to the comment (NOT NULLABLE)
    /// @param video YoutubeVideo related to the comment (NOT NULLABLE)
    /// @param user YoutubeUser related to the comment (NOT NULLABLE)
    /// @param modified Was this a modified comment? (NULLABLE)
    /// @return YoutubeComment entity valid for insertion into the database
    public static YoutubeComment Map(Comments comment,
                                      YoutubeComment parent,
                                      YoutubeChannel channel,
                                      YoutubeVideo video,
                                      YoutubeUser user,
                                      boolean modified)
    {
        var result = new YoutubeComment();

        result.SetId(comment.id);
        result.setParent(parent);
        result.setChannelId(channel.GetId());
        result.setVideoId(video.GetId());
        result.setUserId(user.GetId());

        result.setDateCreated(Instant.ofEpochSecond(comment.timestamp));

        if (modified)
            result.setDateModified(Instant.now());

        result.setApiCreated(false);
        result.setDateDeleted(null);

        result.setText(comment.text);

        // Must set this after the rest of the fields - using the hash calculator!
        result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

        return result;
    }

    /// Creates a valid YoutubeUser from a yt-dlc comment
    /// @param comment yt-dlc comment output
    /// @return valid YoutubeUser for insertion into the local database
    public static YoutubeUser MapToUser(Comments comment)
    {
        var result = new  YoutubeUser();

        result.SetId(comment.authorId);
        result.setApiCreated(false);
        result.setDateCreated(Instant.now());
        result.setDateModified(Instant.now());
        result.setDateDeleted(null);
        result.setName(comment.author);
        result.setUserIconURL(comment.authorThumbnail);
        result.setVerified(comment.authorIsVerified);

        result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

        return result;
    }
}
