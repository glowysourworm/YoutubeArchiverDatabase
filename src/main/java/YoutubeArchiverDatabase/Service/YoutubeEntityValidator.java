package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Model.*;

public class YoutubeEntityValidator
{
    private String validationMessage;

    public YoutubeEntityValidator()
    {
        this.validationMessage = "";
    }

    /// Return last validation message and defaults to empty string
    public String GetLastValidationMessage()
    {
        return this.validationMessage;
    }

    public <T extends YoutubeArchiverEntityBase> boolean Validate(T entity)
    {
        if (entity.getClass().equals(LocalComment.class))
            return Validate((LocalComment) entity);

        else if (entity.getClass().equals(SearchFilter.class))
            return Validate((SearchFilter) entity);

        else if (entity.getClass().equals(ServiceRunner.class))
            return Validate((ServiceRunner) entity);

        else if (entity.getClass().equals(YoutubeUser.class))
            return Validate((YoutubeUser) entity);

        else if (entity.getClass().equals(UserGroup.class))
            return Validate((UserGroup) entity);

        else if (entity.getClass().equals(YoutubeUserChannelMap.class))
            return Validate((YoutubeUserChannelMap) entity);

        else if (entity.getClass().equals(UserGroupUserMap.class))
            return Validate((UserGroupUserMap) entity);

        else if (entity.getClass().equals(YoutubeComment.class))
            return Validate((YoutubeComment) entity);

        else if (entity.getClass().equals(YoutubeCommentHistorical.class))
            return Validate((YoutubeCommentHistorical) entity);

        else if (entity.getClass().equals(YoutubeChannel.class))
            return Validate((YoutubeChannel) entity);

        else if (entity.getClass().equals(YoutubeVideo.class))
            return Validate((YoutubeVideo) entity);

        else if (entity.getClass().equals(YoutubeVideoExtension.class))
            return Validate((YoutubeVideoExtension) entity);

        else if (entity.getClass().equals(YoutubeChat.class))
            return Validate((YoutubeChat) entity);

        else if (entity.getClass().equals(OnlineEntity.class))
            return Validate((OnlineEntity) entity);

        else if (entity.getClass().equals(TrackedEntity.class))
            return Validate((TrackedEntity) entity);

        else
            throw new IllegalArgumentException("Unknown entity type");
    }

    public boolean Validate(LocalComment entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("LocalComment entity is null");

        // Tracked Entity (Base)
        if (entity.getTrackedentity() == null)
        {
            this.validationMessage = "LocalComment base TrackedEntity is null";
            return false;
        }

        if (!ValidateTrackedEntity(entity.getTrackedentity()))
            return false;

        // Non Nullable:  attachedTrackedEntity (FK), important
        if (entity.getAttachedTrackedEntity() == null)
        {
            this.validationMessage = "LocalComment AttachedTrackedEntity (FK) is null";
            return false;
        }
        if (entity.getImportant() == null)
        {
            this.validationMessage = "Boolean LocalComment Important is null";
            return false;
        }

        if (!ValidateTrackedEntity(entity.getAttachedTrackedEntity()))
            return false;

        return true;
    }
    public boolean Validate(SearchFilter entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("SearchFilter entity is null");

        if (entity.getId() == null || entity.getId().isBlank())
        {
            this.validationMessage = "SearchFilter id is null or invalid";
            return false;
        }

        return true;
    }
    public boolean Validate(ServiceRunner entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("ServiceRunner entity is null");

        // Tracked Entity (Base)
        if (entity.getTrackedentity() == null)
        {
            this.validationMessage = "ServiceRunner base TrackedEntity is null";
            return false;
        }

        if (!ValidateTrackedEntity(entity.getTrackedentity()))
            return false;

        // Non Nullable:  videoMetadata, videoComments, videoLiveChats, videoDownload,
        //                videoDownloadAudioOnly, channelVideoList, averageTimeSeconds, attemptCount
        //
        if (entity.getVideoMetadata() == null)
        {
            this.validationMessage = "Boolean ServiceRunner videoMetadata is null";
            return false;
        }
        if (entity.getVideoComments() == null)
        {
            this.validationMessage = "Boolean ServiceRunner videoComments is null";
            return false;
        }
        if (entity.getVideoLiveChats() == null)
        {
            this.validationMessage = "Boolean ServiceRunner videoLiveChats is null";
            return false;
        }
        if (entity.getVideoDownload() == null)
        {
            this.validationMessage = "Boolean ServiceRunner videoDownload is null";
            return false;
        }
        if (entity.getVideoDownloadAudioOnly() == null)
        {
            this.validationMessage = "Boolean ServiceRunner videoDownloadAudioOnly is null";
            return false;
        }
        if (entity.getChannelVideoList() == null)
        {
            this.validationMessage = "Boolean ServiceRunner channelVideoList is null";
            return false;
        }
        if (entity.getAverageTimeSeconds() == null)
        {
            this.validationMessage = "Boolean ServiceRunner averageTimeSeconds is null";
            return false;
        }
        if (entity.getAttemptCount() == null)
        {
            this.validationMessage = "Boolean ServiceRunner attemptCount is null";
            return false;
        }

        return true;
    }

    public boolean Validate(YoutubeUser entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeUser entity is null");

        // Online Entity (PK Base)
        if (entity.getOnlineentity() == null)
        {
            this.validationMessage = "YoutubeUser base entity OnlineEntity is null";
            return false;
        }

        // Online Entity (PK Base)
        if (!ValidateOnlineEntity(entity.getOnlineentity()))
            return false;

        // Non Nullable:  (PK Base), name, verified
        if (entity.getName() == null || entity.getName().isBlank())
        {
            this.validationMessage = "YoutubeUser name is null or invalid";
            return false;
        }
        if (entity.getVerified() == null)
        {
            this.validationMessage = "Boolean YoutubeUser verified is null";
            return false;
        }

        return true;
    }

    public boolean Validate(UserGroup entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("UserGroup entity is null");

        // Tracked Entity (Base)
        if (entity.getTrackedentity() == null)
        {
            this.validationMessage = "UserGroup base TrackedEntity is null";
            return false;
        }

        if (!ValidateTrackedEntity(entity.getTrackedentity()))
            return false;

        // Non Nullable:  (PK Base), name
        if (entity.getName() == null || entity.getName().isBlank())
        {
            this.validationMessage = "UserGroup name is null or invalid";
            return false;
        }

        return true;
    }

    public boolean Validate(YoutubeUserChannelMap entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeUserChannelMap entity is null");

        // Non Nullable:  All fields and FK's

        if (entity.getId() == null || entity.getId().isBlank())
        {
            this.validationMessage = "YoutubeUserChannelMap entity id is null or invalid";
            return false;
        }
        if (entity.getUser() == null)
        {
            this.validationMessage = "YoutubeUserChannel YoutubeUser (FK) is null";
            return false;
        }
        if (entity.getChannel() == null)
        {
            this.validationMessage = "YoutubeUserChannel YoutubeChannel (FK) is null";
            return false;
        }

        if (!Validate(entity.getChannel()) ||
            !Validate(entity.getUser()))
            return false;

        return true;
    }

    public boolean Validate(UserGroupUserMap entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("UserGroupUserMap entity is null");

        // Non Nullable:  All fields and FK's

        if (entity.getId() == null || entity.getId().isBlank())
        {
            this.validationMessage = "UserGroupUserMap entity id is null or invalid";
            return false;
        }
        if (entity.getUser() == null)
        {
            this.validationMessage = "UserGroupUserMap YoutubeUser (FK) is null";
            return false;
        }
        if (entity.getUserGroup() == null)
        {
            this.validationMessage = "UserGroupUserMap YoutubeGroup (FK) is null";
            return false;
        }

        if (!Validate(entity.getUser()) ||
            !Validate(entity.getUserGroup()))
            return false;

        return true;
    }

    public boolean Validate(YoutubeComment entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeComment entity is null");

        // Online Entity (PK Base)
        if (entity.getOnlineentity() == null)
        {
            this.validationMessage = "YoutubeComment base entity OnlineEntity is null";
            return false;
        }

        // Online Entity (PK Base)
        if (!ValidateOnlineEntity(entity.getOnlineentity()))
            return false;

        // Non Nullable:  (PK Base) (userId, channelId, videoId) (and all FK's)
        if (entity.getUser() == null)
        {
            this.validationMessage = "YoutubeVideo User (FK) is null";
            return false;
        }
        if (entity.getChannel() == null)
        {
            this.validationMessage = "YoutubeVideo Channel (FK) is null";
            return false;
        }
        if (entity.getVideo() == null)
        {
            this.validationMessage = "YoutubeVideo Video (FK) is null";
            return false;
        }

        if (!Validate(entity.getVideo()) ||
            !Validate(entity.getChannel()) ||
            !Validate(entity.getUser()))
            return false;

        return true;
    }

    public boolean Validate(YoutubeCommentHistorical entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeCommentHistorical entity is null");

        // Tracked Entity (Base)
        if (entity.getTrackedentity() == null)
        {
            this.validationMessage = "YoutubeCommentHistorical base TrackedEntity is null";
            return false;
        }

        if (!ValidateTrackedEntity(entity.getTrackedentity()))
            return false;

        // Non Nullable:  YoutubeComment (FK)
        if (entity.getComment() == null)
        {
            this.validationMessage = "YoutubeCommentHistory YoutubeComment (FK) is null";
            return false;
        }

        if (!Validate(entity.getComment()))
            return false;

        return true;
    }

    public boolean Validate(YoutubeChannel entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeChannel entity is null");

        // Online Entity (PK Base)
        if (entity.getOnlineentity() == null)
        {
            this.validationMessage = "YoutubeVideo base entity OnlineEntity is null";
            return false;
        }

        // Online Entity (PK Base)
        if (!ValidateOnlineEntity(entity.getOnlineentity()))
            return false;

        // Non Nullable:  (PK Base) (nothing else to do)

        return true;
    }

    public boolean Validate(YoutubeVideo entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeVideo entity is null");

        // Online Entity (PK Base)
        if (entity.getOnlineentity() == null)
        {
            this.validationMessage = "YoutubeVideo base entity OnlineEntity is null";
            return false;
        }

        if (!ValidateOnlineEntity(entity.getOnlineentity()))
            return false;

        if (entity.getChannel() == null)
        {
            this.validationMessage = "YoutubeVideo channel is null";
            return false;
        }

        // Non Nullable:  (PK Base), YoutubeChannel (FK)
        if (!Validate(entity.getChannel()))
            return false;

        return true;
    }

    public boolean Validate(YoutubeVideoExtension entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeVideoExtension entity is null");

        // YoutubeVideo (PK Base)
        if (entity.getYoutubevideo() == null)
        {
            this.validationMessage = "YoutubeVideoExtension base entity YoutubeVideo is null";
            return false;
        }

        if (!Validate(entity.getYoutubevideo()))
            return false;

        // Non Nullable:  (PK Base), videoId (as PK, and FK)
        if (entity.getVideoId() == null || entity.getVideoId().isBlank())
        {
            this.validationMessage = "YoutubeVideoExtension videoId is null or invalid";
            return false;
        }

        return true;
    }

    public boolean Validate(YoutubeChat entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeChat entity is null");

        // Online Entity (PK Base)
        if (entity.getOnlineentity() == null)
        {
            this.validationMessage = "YoutubeChat base entity OnlineEntity is null";
            return false;
        }

        if (!ValidateOnlineEntity(entity.getOnlineentity()))
            return false;

        // Non-Nullable: (PK Base),  YoutubeVideo (FK), userSimpleName, message
        if (entity.getVideo() == null)
        {
            this.validationMessage = "YoutubeChat video is null";
            return false;
        }

        if (!Validate(entity.getVideo()))
            return false;

        if (entity.getUserSimpleName() == null)
        {
            this.validationMessage = "userSimpleName is null";
            return false;
        }
        if (entity.getMessage() == null)
        {
            this.validationMessage = "message is null";
            return false;
        }

        return true;
    }

    private boolean ValidateOnlineEntity(OnlineEntity entity)
    {
        // Tracked Entity (Base)
        if (entity.getTrackedentity() == null)
        {
            this.validationMessage = "OnlineEntity base TrackedEntity is null";
            return false;
        }

        if (!ValidateTrackedEntity(entity.getTrackedentity()))
            return false;

        // Non Nullable:  trackedEntityId, unread, important, suspicious, malicious
        //
        if (entity.getTrackedEntityId() == null || entity.getTrackedEntityId().isBlank())
        {
            this.validationMessage = "Tracked entity id is null or invalid";
            return false;
        }
        if (entity.getImportant() == null)
        {
            this.validationMessage = "Boolean Important is null";
            return false;
        }
        if (entity.getMalicious() == null)
        {
            this.validationMessage = "Boolean Malicious is null";
            return false;
        }
        if (entity.getSuspicious() == null)
        {
            this.validationMessage = "Boolean Suspicious is null";
            return false;
        }
        if (entity.getUnread() == null)
        {
            this.validationMessage = "Boolean Unread is null";
            return false;
        }

        return true;
    }

    private boolean ValidateTrackedEntity(TrackedEntity entity)
    {
        // Non Nullable:  id, dateCreated, dateModified, apiCreated, hashValue
        //

        if (entity.getId() == null ||  entity.getId().isBlank())
        {
            this.validationMessage = "Tracked Entity Id is Null or Invalid";
            return false;
        }
        if (entity.getApiCreated() == null)
        {
            this.validationMessage = "Boolean Api created is null";
            return false;
        }
        if (entity.getDateCreated() == null)
        {
            this.validationMessage = "Instant Date created is null";
            return false;
        }
        if (entity.getDateModified() == null)
        {
            this.validationMessage = "Instant Date modified is null";
            return false;
        }
        if (entity.getHashValue() == null || entity.getHashValue().isBlank())
        {
            this.validationMessage = "Hash value is null or invalid";
            return false;
        }

        return true;
    }
}
