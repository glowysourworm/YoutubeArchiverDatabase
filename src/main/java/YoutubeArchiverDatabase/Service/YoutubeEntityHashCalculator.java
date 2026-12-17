package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;

import java.util.Objects;

/// Class for calculating hash values based on the entity data that we care about
/// for showing "if the entity has changed". This will be separated from the hash
/// code calculations for the entities themselves so as not to mix up how we're
/// getting and setting the "hashValue" (which relates to the etag).
public final class YoutubeEntityHashCalculator
{
    public static String CreateHashValue(YoutubeArchiverEntityBase entity)
    {
        if (entity.getClass() == LocalComment.class)
            return CreateHashValue((LocalComment)entity);

        else if (entity.getClass() == SearchFilter.class)
            return CreateHashValue((SearchFilter)entity);

        else if (entity.getClass() == ServiceRunner.class)
            return CreateHashValue((ServiceRunner)entity);

        else if (entity.getClass() == UserGroup.class)
            return CreateHashValue((UserGroup)entity);

        else if (entity.getClass() == YoutubeChannel.class)
            return CreateHashValue((YoutubeChannel) entity);

        else if (entity.getClass() == YoutubeChat.class)
            return CreateHashValue((YoutubeChat)entity);

        else if (entity.getClass() == YoutubeComment.class)
            return CreateHashValue((YoutubeComment) entity);

        else if (entity.getClass() == YoutubeCommentHistorical.class)
            return CreateHashValue((YoutubeCommentHistorical) entity);

        else if (entity.getClass() == YoutubeUser.class)
            return CreateHashValue((YoutubeUser) entity);

        else if (entity.getClass() == YoutubeVideo.class)
            return CreateHashValue((YoutubeVideo) entity);

        else if (entity.getClass() == YoutubeVideoExtension.class)
            return CreateHashValue((YoutubeVideoExtension) entity);

        else
            throw new IllegalArgumentException(
                    "Entity type not recognized:  Must derive from YoutubeArchiverEntityBase");
    }

    /// Creates the hash value for the entity LocalComment (takes into account the logic of how the entity was created)
    ///
    /// @param comment The entity which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(LocalComment comment)
    {
        return String.valueOf(Objects.hash(comment.getAttachedTrackedEntityId(),
                                           comment.getImportant(),
                                           comment.getText()));
    }

    /// Creates the hash value for the entity SearchFilter (takes into account the logic of how the entity was created)
    ///
    /// @param filter The entity which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(SearchFilter filter)
    {
        return String.valueOf(Objects.hash(filter.getId()));
    }

    /// Creates the hash value for the entity ServiceRunner (takes into account the logic of how the entity was created)
    ///
    /// @param runner The entity which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(ServiceRunner runner)
    {
        return String.valueOf(Objects.hash(runner.getAttemptCount(),
                                           runner.getAverageTimeSeconds(),
                                           runner.getServiceRunnerTypeId()));
    }

    /// Creates the hash value for the entity UserGroup (takes into account the logic of how the entity was created)
    ///
    /// @param userGroup The entity which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(UserGroup userGroup)
    {
        return String.valueOf(Objects.hash(userGroup.getName(),
                                           userGroup.getDescription()));
    }

    /// Creates the hash value for the entity YoutubeChat (takes into account the logic of how the entity was created)
    ///
    /// @param chat The chat which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeChat chat)
    {
        return String.valueOf(Objects.hash(chat.getUserSimpleName(),
                                           chat.getUserImageUrl(),
                                           chat.getPostedTimestamp(),
                                           chat.getVideoTimestamp(),
                                           chat.getUserImageUrl(),
                                           chat.getMessage()));
    }

    /// Creates the hash value for the entity YoutubeChannel (takes into account the logic of how the entity was created)
    ///
    /// @param channel The channel which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeChannel channel)
    {
        return String.valueOf(Objects.hash(channel.getTitle(),
                                           channel.getDescription(),
                                           channel.getFollowerCount(),
                                           channel.getThumbnailURL(),
                                           channel.getBannerURL(),
                                           channel.getSubscribed(),
                                           channel.getVerified()));
    }

    /// Creates the hash value for the entity YoutubeComment (takes into account the logic of how the entity was created)
    ///
    /// @param comment The comment which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeComment comment)
    {
        return String.valueOf(Objects.hash(comment.getText()));
    }

    /// Creates the hash value for the entity YoutubeCommentHistorical (takes into account the logic of how the entity was created)
    ///
    /// @param comment The comment which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeCommentHistorical comment)
    {
        return String.valueOf(Objects.hash(comment.getText()));
    }

    /// Creates the hash value for the entity YoutubeUser (takes into account the logic of how the entity was created)
    ///
    /// @param user The user which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeUser user)
    {
        return String.valueOf(Objects.hash(user.getName(), user.getUserIconURL(), user.getVerified()));
    }

    /// Creates the hash value for the entity YoutubeVideo (takes into account the logic of how the entity was created)
    ///
    /// @param video The video which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeVideo video)
    {
        // Field Values:  see yt-dlp. this data is kept online; and will be consistent with the method of download.
        return String.valueOf(Objects.hash(video.getTitle(),
                                           video.getImageURL()));
    }

    /// Creates the hash value for the entity YoutubeVideoExtension (takes into account the logic of how the entity was created)
    ///
    /// @param videoExtension The videoExtension which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeVideoExtension videoExtension)
    {
        // Field Values:  see yt-dlp. this data is kept online; and will be consistent with the method of download.
        return String.valueOf(Objects.hash(videoExtension.getDuration(),
                                           videoExtension.getViewCount(),
                                           videoExtension.getLikeCount(),
                                           videoExtension.getCommentCount(),
                                           videoExtension.getIsLive(),
                                           videoExtension.getWasLive(),
                                           videoExtension.getIsDownloaded(),
                                           videoExtension.getIsAudioOnlyDownload(),
                                           videoExtension.getFormatExtension(),
                                           videoExtension.getFullTitle(),
                                           videoExtension.getCategories(),
                                           videoExtension.getDescriptionFileName(),
                                           videoExtension.getTags(),
                                           videoExtension.getFormatName(),
                                           videoExtension.getFormatsFileName(),
                                           videoExtension.getMediaFileName()));
    }
}
