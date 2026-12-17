package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerTypes;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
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
        destination.setId(source.getId());
        destination.setApiCreated(source.getApiCreated());
        destination.setDateCreated(source.getDateCreated());
        destination.setDateDeleted(source.getDateDeleted());
        destination.setDateModified(source.getDateModified());

        // NOTE:  Hash Value is mapped here!
        destination.setHashValue(source.getHashValue());
    }

    /// Maps every property from source -> destination except for the hash value (which varies per entity)
    public static void Map(OnlineEntity source, OnlineEntity destination)
    {
        destination.setImportant(source.getImportant());
        destination.setMalicious(source.getMalicious());
        destination.setSuspicious(source.getSuspicious());
        destination.setUnread(source.getUnread());
        destination.setDateDeletedOnline(source.getDateDeletedOnline());
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeChannel Map(YoutubeChannel entity)
    {
        var result = new YoutubeChannel();

        result.setOnlineEntityId(entity.getOnlineEntityId());
        result.setTitle(entity.getTitle());
        result.setDescription(entity.getDescription());
        result.setThumbnailURL(entity.getThumbnailURL());
        result.setBannerURL(entity.getBannerURL());
        result.setVerified(entity.getVerified());
        result.setSubscribed(entity.getSubscribed());
        result.setFollowerCount(entity.getFollowerCount());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeVideo Map(YoutubeVideo entity)
    {
        var result = new YoutubeVideo();

        result.setOnlineEntityId(entity.getOnlineEntityId());
        result.setChannelId(entity.getChannelId());
        result.setTitle(entity.getTitle());
        result.setImageURL(entity.getImageURL());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeVideoExtension Map(YoutubeVideoExtension entity)
    {
        var result = new YoutubeVideoExtension();

        result.setVideoId(entity.getVideoId());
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
        result.setDescriptionFileName(entity.getDescriptionFileName());
        result.setMediaFileName(entity.getMediaFileName());
        result.setCategories(entity.getCategories());
        result.setTags(entity.getTags());
        result.setFormatId(entity.getFormatId());
        result.setFormatExtension(entity.getFormatExtension());
        result.setFormatName(entity.getFormatName());
        result.setFormatsFileName(entity.getFormatsFileName());
        result.setSubtitlesFileName(entity.getSubtitlesFileName());
        result.setLiveStatus(entity.getLiveStatus());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeUser Map(YoutubeUser entity)
    {
        var result = new YoutubeUser();

        result.setOnlineEntityId(entity.getOnlineEntityId());
        result.setName(entity.getName());
        result.setUserIconURL(entity.getUserIconURL());
        result.setVerified(entity.getVerified());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeComment Map(YoutubeComment entity)
    {
        var result = new YoutubeComment();

        result.setOnlineEntityId(entity.getOnlineEntityId());
        result.setParentId(entity.getParentId());
        result.setUserId(entity.getUserId());
        result.setChannelId(entity.getChannelId());
        result.setVideoId(entity.getVideoId());
        result.setText(entity.getText());

        return result;
    }

    /// Creates a new entity based on the entity passed here
    /// @param entity Entity to map to a new entity
    /// @return A new (valid) entity through the entire table hierarchy
    public static YoutubeChat Map(YoutubeChat entity)
    {
        var result = new YoutubeChat();

        result.setOnlineEntityId(entity.getOnlineEntityId());
        result.setVideoId(entity.getVideoId());
        result.setUserChannelId(entity.getUserChannelId());
        result.setUserSimpleName(entity.getUserSimpleName());
        result.setUserImageUrl(entity.getUserImageUrl());
        result.setPostedTimestamp(entity.getPostedTimestamp());
        result.setVideoTimestamp(entity.getVideoTimestamp());
        result.setMessage(entity.getMessage());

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
        result.setTitle(null);
        result.setDescription(null);
        result.setFollowerCount(null);
        result.setThumbnailURL(null);
        result.setBannerURL(null);
        result.setSubscribed(null);
        result.setVerified(null);

        // Required
        result.setOnlineEntityId(channelId);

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
        result.setTitle(title);
        result.setThumbnailURL(thumbnailURL);
        result.setBannerURL(bannerURL);
        result.setDescription(description);
        result.setFollowerCount(followerCount);
        result.setVerified(verified);
        result.setSubscribed(subscribed);

        // Required (PK)
        result.setOnlineEntityId(channelId);

        return result;
    }

    /// Creates a clone of the service runner. This is usually done for the defaults stored in the configuration
    /// @param serviceRunner Any other service runner
    /// @param targetId ID of the OnlineEntity target (this is primarily here just as a reminder to set it)
    /// @return A local entity for storage
    public static ServiceRunner CreateNew(ServiceRunner serviceRunner, String targetId) throws IllegalArgumentException
    {
        // Sets Base Entity Defaults (valid) (will require PK using SetId)
        var result = new ServiceRunner();

        // Required PK (constructor), all FK's
        result.setTargetId(targetId);
        result.setServiceRunnerTypeId(serviceRunner.getServiceRunnerTypeId());

        // Non-Nullable
        result.setAttemptCount(serviceRunner.getAttemptCount());
        result.setAttemptFrequencySeconds(serviceRunner.getAttemptFrequencySeconds());
        result.setAttemptMaxRetries(serviceRunner.getAttemptMaxRetries());
        result.setAttemptRetryCount(serviceRunner.getAttemptRetryCount());
        result.setAudioOnly(serviceRunner.getAudioOnly());
        result.setAverageTimeSeconds(serviceRunner.getAverageTimeSeconds());
        result.setEmbedSubtitles(serviceRunner.getEmbedSubtitles());
        result.setIncludeComments(serviceRunner.getIncludeComments());
        result.setIncludeDescription(serviceRunner.getIncludeDescription());
        result.setIncludeFormats(serviceRunner.getIncludeFormats());
        result.setIncludeLiveChat(serviceRunner.getIncludeLiveChat());
        result.setIncludeMediaFile(serviceRunner.getIncludeMediaFile());
        result.setIncludeSubtitles(serviceRunner.getIncludeSubtitles());
        result.setSubtitleFormat(serviceRunner.getSubtitleFormat());
        result.setSubtitleLanguage(serviceRunner.getSubtitleLanguage());
        result.setVideoFormatId(serviceRunner.getVideoFormatId());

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

        result.setId(UUID.randomUUID().toString());
        result.setDescription(type.getDescription());
        result.setName(type.getName());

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
        result.setFollowerCount(metadata.channel_follower_count);
        result.setTitle(metadata.channel);
        result.setVerified(metadata.channel_is_verified);

        // Sets Base Entity Ids (required)
        result.setOnlineEntityId(metadata.channel_id);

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
        result.setOnlineEntityId(metadata.id);
        result.setChannelId(metadata.channel_id);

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
            result.setVideoId(video.GetId());

            result.setCategories(String.join(", ", metadata.categories));
            result.setCommentCount(metadata.comment_count);
            result.setDescriptionFileName(descriptionFileName);
            result.setDuration(LocalTime.ofSecondOfDay(metadata.duration));  // Duration was in seconds
            result.setFormatExtension(metadata.ext);
            result.setFormatId(metadata.format_id);
            result.setFormatName(metadata.format);
            result.setFormatsFileName(formatsFileName);
            result.setFullTitle(metadata.fulltitle);
            result.setIsAudioOnlyDownload(downloadAudioOnly);
            result.setIsDownloaded(downloadIncluded);
            result.setIsLive(metadata.is_live);
            result.setLikeCount(metadata.like_count);
            result.setLiveStatus(metadata.live_status);
            result.setMediaFileName(mediaFileName);
            result.setTags(String.join(", ", metadata.tags));
            result.setViewCount(metadata.view_count);
            result.setWasLive(metadata.was_live);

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
        result.setOnlineEntityId(comment.id);
        result.setParentId(parentId);
        result.setChannelId(channelId);
        result.setVideoId(videoId);
        result.setUserId(userId);

        result.setText(comment.text);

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
        result.setOnlineEntityId(comment.author_id);
        result.setName(comment.author);
        result.setUserIconURL(comment.author_thumbnail);
        result.setVerified(comment.author_is_verified);

        return result;
    }
}
