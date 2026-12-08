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
    /// Maps every property from source -> destination except for the hash value (which varies per entity)
    private static void Map(TrackedEntity source, TrackedEntity destination)
    {
        destination.setId(source.getId());
        destination.setApiCreated(source.getApiCreated());
        destination.setDateCreated(source.getDateCreated());
        destination.setDateDeleted(source.getDateDeleted());
        destination.setDateModified(source.getDateModified());

        // NOTE:  Hash Value is mapped here!
        destination.setHashValue(source.getHashValue());
    }

    /// Maps every property from source -> destination except for the hash value (which varies per entity)
    private static void Map(OnlineEntity source, OnlineEntity destination)
    {
        // Tracked Entity
        Map(source.getTrackedentity(),destination.getTrackedentity());

        destination.setImportant(source.getImportant());
        destination.setMalicious(source.getMalicious());
        destination.setSuspicious(source.getSuspicious());
        destination.setUnread(source.getUnread());
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeChannel Map(YoutubeChannel entity)
    {
        var result = new YoutubeChannel();

        result.setName(entity.getName());
        result.setImageURL(entity.getImageURL());
        result.setDescription(entity.getDescription());
        result.setFollowerCount(entity.getFollowerCount());
        result.setVerified(entity.getVerified());

        Map(entity.GetOnlineEntity(), result.GetOnlineEntity());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeVideo Map(YoutubeVideo entity)
    {
        var result = new YoutubeVideo();

        result.setChannel(entity.getChannel());
        result.setTitle(entity.getTitle());
        result.setImageURL(entity.getImageURL());

        Map(entity.GetOnlineEntity(), result.GetOnlineEntity());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeVideoExtension Map(YoutubeVideoExtension entity)
    {
        var result = new YoutubeVideoExtension();

        result.setVideoId(entity.getVideoId());
        result.setYoutubevideo(entity.getYoutubevideo());
        result.setDuration(entity.getDuration());
        result.setViewCount(entity.getViewCount());
        result.setLikeCount(entity.getLikeCount());
        result.setCommentCount(entity.getCommentCount());
        result.setIsLive(entity.getIsLive());
        result.setWasLive(entity.getWasLive());
        result.setIsDownloaded(entity.getIsDownloaded());
        result.setIsAudioOnlyDownload(entity.getIsAudioOnlyDownload());
        result.setFormatExtension(entity.getFormatExtension());
        result.setFullTitle(entity.getFullTitle());
        result.setFileName(entity.getFileName());
        result.setDescription(entity.getDescription());

        Map(entity.GetOnlineEntity(), result.GetOnlineEntity());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeUser Map(YoutubeUser entity)
    {
        var result = new YoutubeUser();

        result.setName(entity.getName());
        result.setUserIconURL(entity.getUserIconURL());
        result.setVerified(entity.getVerified());

        Map(entity.GetOnlineEntity(), result.GetOnlineEntity());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeComment Map(YoutubeComment entity)
    {
        var result = new YoutubeComment();

        result.setParent(entity.getParent());
        result.setUser(entity.getUser());
        result.setChannel(entity.getChannel());
        result.setVideo(entity.getVideo());
        result.setText(entity.getText());

        Map(entity.GetOnlineEntity(), result.GetOnlineEntity());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeChat Map(YoutubeChat entity)
    {
        var result = new YoutubeChat();

        result.setVideo(entity.getVideo());
        result.setUserChannelId(entity.getUserChannelId());
        result.setUserSimpleName(entity.getUserSimpleName());
        result.setUserImageUrl(entity.getUserImageUrl());
        result.setPostedTimestamp(entity.getPostedTimestamp());
        result.setVideoTimestamp(entity.getVideoTimestamp());
        result.setMessage(entity.getMessage());

        Map(entity.GetOnlineEntity(), result.GetOnlineEntity());

        return result;
    }

    public static YoutubeArchiverEntityBase Map(YoutubeArchiverEntityBase entity)
    {
        if (entity.getClass() == YoutubeChannel.class)
            return Map((YoutubeChannel) entity);

        else if (entity.getClass() == YoutubeVideo.class)
            return Map((YoutubeVideo) entity);

        else if (entity.getClass() == YoutubeVideoExtension.class)
            return Map((YoutubeVideoExtension) entity);

        else if (entity.getClass() == YoutubeUser.class)
            return Map((YoutubeUser) entity);

        else if (entity.getClass() == YoutubeComment.class)
            return Map((YoutubeComment) entity);

        else if (entity.getClass() == YoutubeChat.class)
            return Map((YoutubeChat) entity);

        else
            throw new IllegalArgumentException("Unhandled entity class (YoutubeEntityMapper.Map): " + entity.getClass().getName());
    }

    /// Creates channel based on minimum requirements for putting it into the database
    /// @param channelId String ID of the channel (SHOULD NOT BE THE @Channel ID)
    /// @param apiCreated Created using the Google API
    /// @return A local entity for storage
    public static YoutubeChannel CreateNew(String channelId, boolean apiCreated) throws IllegalArgumentException
    {
        if (channelId == null || channelId.isEmpty())
            throw new IllegalArgumentException("channelId cannot be null or empty");

        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new YoutubeChannel();

        // Nullable
        result.setDateDeleted(null);
        result.setDescription(null);
        result.setFollowerCount(null);
        result.setImageURL(null);
        result.setName(null);
        result.setVerified(null);

        // Required
        result.SetId(channelId);
        result.setApiCreated(apiCreated);

        // HASH VALUE:  This must be set last using the calculator!
        result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

        return result;
    }

    /// Creates channel based on minimum requirements for putting it into the database
    /// @param metadata Metadata of the channel returned from a video download via yt-dlp
    /// @return A local entity for storage
    public static YoutubeChannel Map(YoutubeVideoMetadata metadata) throws IllegalArgumentException
    {
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new YoutubeChannel();

        // Nullable
        result.setDescription(null);
        result.setFollowerCount(metadata.channelFollowerCount);
        result.setImageURL(null);
        result.setName(metadata.channel);
        result.setVerified(metadata.channelIsVerified);

        // Sets Base Entity Ids (required)
        result.SetId(metadata.channelId);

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

        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new YoutubeVideo();

        // Nullable
        result.setImageURL(metadata.thumbnail);
        result.setTitle(metadata.title);

        // Sets Base Entity Ids (required)
        result.SetId(metadata.id);

        // Required
        result.setApiCreated(false);
        result.setChannel(channel);
        result.setDateCreated(Instant.now());
        result.setDateModified(Instant.now());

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
            // Sets Base Entity Defaults (valid) (will require PK using SetId)
            var result = new  YoutubeVideoExtension();

            // Sets Base Entity Ids (required)
            result.SetId(video.GetId());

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

            // HASH VALUE:  This must be set last using the calculator!
            result.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(result));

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
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new YoutubeComment();

        // Sets Base Entity Ids (required)
        result.SetId(comment.id);
        result.setParent(parent);
        result.setChannel(channel);
        result.setVideo(video);
        result.setUser(user);

        result.setDateCreated(Instant.ofEpochSecond(comment.timestamp));
        result.setDateModified(Instant.ofEpochSecond(comment.timestamp));
        result.setApiCreated(false);

        // Modified!
        if (modified)
            result.setDateModified(Instant.now());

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
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new  YoutubeUser();

        // Sets Base Entity Ids (required)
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
