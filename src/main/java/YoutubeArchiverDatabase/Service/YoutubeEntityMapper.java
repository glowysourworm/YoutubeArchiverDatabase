package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerTypes;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.time.LocalTime;
import java.util.UUID;

/// Maps types to <-> from YoutubeArchiverDatabase entities
public class YoutubeEntityMapper
{
    /// Returns true if the entity shares a table hierarchy with TrackedEntity. (This will include any
    /// tables that share a hierarchy with OnlineEntity).
    /// @param type Type of entity
    /// @return True if the entity shares a table hierarchy with TrackedEntity
    /// @param <T> Type of entity
    public static <T extends YoutubeArchiverEntityBase> boolean IsTrackedEntity(Class<T> type)
    {
        return type.equals(LocalComment.class) ||
               type.equals(ServiceRunner.class) ||
               type.equals(UserGroup.class) ||
               type.equals(YoutubeCommentHistorical.class);
    }

    /// Returns true if the entity shares a table hierarchy with OnlineEntity - which will include all
    /// TrackedEntity instances.
    /// @param type Type of entity
    /// @return True if the entity shares a table hierarchy with OnlineEntity
    /// @param <T> Type of entity
    public static <T extends YoutubeArchiverEntityBase> boolean IsOnlineEntity(Class<T> type)
    {
        // NOTE:  The YoutubeVideo is an OnlineEntity; but the YoutubeVideoExtension does not itself carry
        //        any tracking information. That is left to the hash value calculation of the YoutubeVideo.

        return type.equals(YoutubeChannel.class) ||
               type.equals(YoutubeChat.class) ||
               type.equals(YoutubeComment.class) ||
               type.equals(YoutubeUser.class) ||
               type.equals(YoutubeVideo.class);
    }


    /// Maps every property from source -> destination except for the hash value (which varies per entity)
    public static void Map(TrackedEntity source, TrackedEntity destination)
    {
        destination.id = source.id;
        destination.apiCreated = source.apiCreated;
        destination.dateCreated = source.dateCreated;
        destination.dateDeleted = source.dateDeleted;
        destination.dateModified = source.dateModified;

        // NOTE:  Hash Value is mapped here!
        destination.hashValue = source.hashValue;
    }

    /// Maps every property from source -> destination except for the hash value (which varies per entity)
    public static void Map(OnlineEntity source, OnlineEntity destination)
    {
        destination.important = source.important;
        destination.malicious = source.malicious;
        destination.suspicious = source.suspicious;
        destination.unread = source.unread;
        destination.dateDeletedOnline = source.dateDeletedOnline;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeChannel Map(YoutubeChannel entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return mapper.convertValue(entity, YoutubeChannel.class);
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeVideo Map(YoutubeVideo entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return mapper.convertValue(entity, YoutubeVideo.class);
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeVideoExtension Map(YoutubeVideoExtension entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return mapper.convertValue(entity, YoutubeVideoExtension.class);
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeUser Map(YoutubeUser entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return mapper.convertValue(entity, YoutubeUser.class);
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeComment Map(YoutubeComment entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return mapper.convertValue(entity, YoutubeComment.class);
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeChat Map(YoutubeChat entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return mapper.convertValue(entity, YoutubeChat.class);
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
        result.title = null;
        result.description = null;
        result.followerCount = null;
        result.thumbnailURL = null;
        result.bannerURL = null;
        result.subscribed = null;
        result.verified = null;
        result.owned = null;

        // Required
        result.onlineEntityId = channelId;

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
        result.onlineEntityId = channelId;

        return result;
    }

    /// Creates a clone of the service runner. This is usually done for the defaults stored in the configuration
    /// @param serviceRunner Any other service runner
    /// @param targetId ID of the OnlineEntity target (this is primarily here just as a reminder to set it)
    /// @return A local entity for storage
    public static ServiceRunner CreateNew(ServiceRunner serviceRunner, String targetId) throws IllegalArgumentException
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        var result = mapper.convertValue(serviceRunner, ServiceRunner.class);

        // Target Id
        result.targetId = targetId;

        return result;
    }

    /// NOTE:  CREATES A NEW ID FOR THE ENUM TYPE!!! Creates ServiceRunnerType based on minimum requirements
    /// for putting it into the database. This is also an entity that requires validation on startup - mirroring
    /// an enum in the application.
    /// @param type ServiceRunnerTypes enum instance
    /// @return A local entity for storage
    public static ServiceRunnerType CreateNew(ServiceRunnerTypes type) throws IllegalArgumentException
    {
        var result = new ServiceRunnerType();

        result.id = UUID.randomUUID().toString();
        result.description = type.getDescription();
        result.name = type.getName();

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
        result.onlineEntityId = metadata.channel_id;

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
        result.onlineEntityId = metadata.id;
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
            result.videoId = video.onlineEntityId;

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
        result.onlineEntityId = comment.id;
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
        result.onlineEntityId = comment.author_id;
        result.name = comment.author;
        result.userIconURL = comment.author_thumbnail;
        result.verified = comment.author_is_verified;

        return result;
    }
}
