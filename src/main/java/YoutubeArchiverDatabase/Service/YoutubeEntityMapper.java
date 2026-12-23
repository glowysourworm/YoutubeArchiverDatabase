package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.time.LocalTime;

/// Maps types to <-> from YoutubeArchiverDatabase entities
public class YoutubeEntityMapper
{
    public static <T extends YoutubeArchiverEntityBase> T Map(T entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return (T)mapper.convertValue(entity, entity.getClass());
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
        result.title = null;
        result.description = null;
        result.followerCount = null;
        result.thumbnailURL = null;
        result.bannerURL = null;
        result.subscribed = null;
        result.verified = null;
        result.owned = null;

        // Required
        result.id = channelId;

        return result;
    }

    /// Creates a YoutubeChannel from data collected from a 3rd party.
    /// @param channelId Channel ID
    /// @param title Channel title or name
    /// @param description Channel description
    /// @param thumbnailURL Channel image URL (typically "default" thumbnail from Google's API)
    /// @param bannerURL Channel banner URL
    /// @param subscribed (nullable) subscription flag for the user's channel
    /// @param verified (nullable) Verification flag (does not come from Google's API)
    /// @param followerCount Channel subscriber count
    /// @return A new YoutubeChannel entity for sending to the database. Will require an OnlineEntity; and TrackedEntity.
    public static YoutubeChannel CreateNew(String channelId,
                                           String title,
                                           String description,
                                           String thumbnailURL,
                                           String bannerURL,
                                           Boolean subscribed,
                                           Boolean verified,
                                           int followerCount)
    {
        if (channelId == null || channelId.isEmpty())
            throw new IllegalArgumentException("channelId cannot be null or empty");

        // Sets Base Entity Defaults (valid) (will require PK)
        var result = new YoutubeChannel();

        // Nullable
        result.title = title;
        result.description = description;
        result.thumbnailURL = thumbnailURL;
        result.bannerURL = bannerURL;
        result.subscribed = subscribed;
        result.verified = verified;
        result.followerCount = followerCount;

        // Required (PK)
        result.id = channelId;

        return result;
    }

    /// Creates a clone of the service runner. This is usually done for the defaults stored in the configuration
    /// @param serviceRunner Any other service runner
    /// @param videoId ID of the video target (this is primarily here just as a reminder to set it)
    /// @return A local entity for storage
    public static ServiceRunnerVideo CreateNew(ServiceRunnerVideo serviceRunner, String videoId) throws IllegalArgumentException
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        var result = mapper.convertValue(serviceRunner, ServiceRunnerVideo.class);

        // Target Id
        result.videoId = videoId;

        return result;
    }

    /// Creates channel based on minimum requirements for putting it into the database
    /// @param metadata Metadata of the channel returned from a video download via yt-dlp
    /// @return A local entity for storage
    public static YoutubeChannel Map(YoutubeVideoMetadata metadata) throws IllegalArgumentException
    {
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new YoutubeChannel();

        // Nullable (other nullable fields are left out)
        result.followerCount = metadata.channel_follower_count;
        result.title = metadata.channel;
        result.verified = metadata.channel_is_verified;

        // Sets Base Entity Ids (required)
        result.id = metadata.channel_id;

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
        result.imageURL = metadata.thumbnail;
        result.title = metadata.title;

        // Sets Base Entity Ids (required)
        result.id = metadata.id;
        result.channelId = metadata.channel_id;

        return result;
    }

    /// Maps a YoutubeVideo entity + yt-dlp downloader metadata into a new YoutubeVideoExtension entity. There
    /// should be one of these per YoutubeVideo.
    /// @param video YoutubeVideo entity (valid)
    /// @param metadata yt-dlp metadata result
    /// @param mediaFileName Name of file inside of the destination folder (with extension)
    /// @param descriptionFileName Name of the description file (.description) which has the extended video description
    /// @param formatsFileName Name of file (.formats) which has the format JSON data for the video (allowing users to chose format preferences)
    /// @param downloadIncluded Set to true if there was a download included for this entity
    /// @param downloadAudioOnly Set to true if the download was audio only
    /// @return YoutubeVideoExtension ready for insertion into the database
    public static YoutubeVideoExtension Map(YoutubeVideo video,
                                            YoutubeVideoMetadata metadata,
                                            String mediaFileName,
                                            String descriptionFileName,
                                            String formatsFileName,
                                            boolean downloadIncluded,
                                            boolean downloadAudioOnly)
    {
        try
        {
            // Sets Base Entity Defaults (valid) (will require PK using SetId)
            var result = new  YoutubeVideoExtension();

            // Sets Base Entity Ids (required)
            result.videoId = video.id;

            result.categories = String.join(", ", metadata.categories);
            result.commentCount = metadata.comment_count;
            result.descriptionFileName = descriptionFileName;
            result.duration = LocalTime.ofSecondOfDay(metadata.duration);  // Duration was in seconds
            result.formatExtension = metadata.ext;
            result.formatId = metadata.format_id;
            result.formatName = metadata.format;
            result.formatsFileName = formatsFileName;
            result.fullTitle = metadata.fulltitle;
            result.isAudioOnlyDownload = downloadAudioOnly;
            result.isDownloaded = downloadIncluded;
            result.isLive = metadata.is_live;
            result.likeCount = metadata.like_count;
            result.liveStatus = metadata.live_status;
            result.mediaFileName = mediaFileName;
            result.tags = String.join(", ", metadata.tags);
            result.viewCount = metadata.view_count;
            result.wasLive = metadata.was_live;

            return result;
        }
        catch ( Exception e)
        {
            ApplicationLog.System().Error("Error converting metadata timestamp to local time").Publish();
        }

        return null;
    }

    /// Maps the comment data to the final YoutubeComment entity
    /// @param comment Input comment from yt-dlp
    /// @param parentId YoutubeComment ID that was the parent (NULLABLE)
    /// @param channelId YoutubeChannel ID related to the comment (NOT NULLABLE)
    /// @param videoId YoutubeVideo ID related to the comment (NOT NULLABLE)
    /// @param userId YoutubeUser ID related to the comment (NOT NULLABLE)
    /// @return YoutubeComment entity valid for insertion into the database
    public static YoutubeComment Map(Comment comment,
                                     String parentId,
                                     String channelId,
                                     String videoId,
                                     String userId)
    {
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new YoutubeComment();

        // Sets Base Entity Ids (required)
        result.id = comment.id;
        result.parentId = parentId;
        result.channelId = channelId;
        result.videoId = videoId;
        result.userId = userId;

        result.text = comment.text;

        return result;
    }

    /// Creates a valid YoutubeUser from a yt-dlc comment
    /// @param comment yt-dlc comment output
    /// @return valid YoutubeUser for insertion into the local database
    public static YoutubeUser MapToUser(Comment comment)
    {
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new  YoutubeUser();

        // Sets Base Entity Ids (required)
        result.id = comment.author_id;
        result.name = comment.author;
        result.userIconURL = comment.author_thumbnail;
        result.verified = comment.author_is_verified;

        return result;
    }
}
