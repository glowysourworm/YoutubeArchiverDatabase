package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Model.*;

import java.util.Objects;

/// Class for calculating hash values based on the entity data that we care about
/// for showing "if the entity has changed". This will be separated from the hash
/// code calculations for the entities themselves so as not to mix up how we're
/// getting and setting the "hashValue" (which relates to the etag).
public final class YoutubeEntityHashCalculator
{
    public static String CreateHashValue(YoutubeArchiverEntityBase entity)
    {
        if (entity.getClass() == YoutubeChannel.class)
            return CreateHashValue((YoutubeChannel) entity);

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
            throw new IllegalArgumentException("Entity type not recognized:  Must derive from YoutubeArchiverHashedEntity");
    }

    /// Creates the hash value for the entity YoutubeChannel (takes into account the logic of how the entity was created)
    /// @param channel The channel which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeChannel channel)
    {
        if (channel.getApiCreated())
        {
            return channel.getHashValue();
        }
        else
        {
            return String.valueOf(Objects.hash(channel.getDescription(),
                                               channel.getImageURL(),
                                               channel.getName(),
                                               channel.getFollowerCount(),
                                               channel.getVerified()));
        }
    }

    /// Creates the hash value for the entity YoutubeComment (takes into account the logic of how the entity was created)
    /// @param comment The comment which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeComment comment)
    {
        if (comment.getApiCreated())
        {
            return comment.getHashValue();
        }
        else
        {
            return String.valueOf(Objects.hash(comment.getText()));
        }
    }

    /// Creates the hash value for the entity YoutubeCommentHistorical (takes into account the logic of how the entity was created)
    /// @param comment The comment which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeCommentHistorical comment)
    {
        if (comment.getApiCreated())
        {
            return comment.getHashValue();
        }
        else
        {
            return String.valueOf(Objects.hash(comment.getText()));
        }
    }

    /// Creates the hash value for the entity YoutubeUser (takes into account the logic of how the entity was created)
    /// @param user The user which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeUser user)
    {
        if (user.getApiCreated())
        {
            return user.getHashValue();
        }
        else
        {
            return String.valueOf(Objects.hash(user.getName(), user.getUserIconURL(), user.getVerified()));
        }
    }

    /// Creates the hash value for the entity YoutubeVideo (takes into account the logic of how the entity was created)
    /// @param video The video which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeVideo video)
    {
        if (video.getApiCreated())
        {
            return video.getHashValue();
        }
        else
        {
            // Field Values:  see yt-dlp. this data is kept online; and will be consistent with the method of download.
            return String.valueOf(Objects.hash(video.getTitle(),
                                               video.getImageURL()));
        }
    }

    /// Creates the hash value for the entity YoutubeVideoExtension (takes into account the logic of how the entity was created)
    /// @param videoExtension The videoExtension which is to be directly persisted
    /// @return Calculated hash value
    public static String CreateHashValue(YoutubeVideoExtension videoExtension)
    {
        if (videoExtension.getApiCreated())
        {
            return videoExtension.getHashValue();
        }
        else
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
                                               videoExtension.getFileName(),
                                               videoExtension.getDescription()));
        }
    }
}
