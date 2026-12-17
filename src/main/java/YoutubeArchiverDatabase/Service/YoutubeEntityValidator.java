package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;

import java.time.Instant;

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

        else if (entity.getClass().equals(ServiceRunnerLog.class))
            return Validate((ServiceRunnerLog) entity);

        else if (entity.getClass().equals(ServiceRunnerType.class))
            return Validate((ServiceRunnerType) entity);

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
            return ValidateOnlineEntity((OnlineEntity) entity);

        else if (entity.getClass().equals(TrackedEntity.class))
            return ValidateTrackedEntity((TrackedEntity) entity);

        else
            throw new IllegalArgumentException("Unknown entity type (YoutubeEntityValidator)");
    }
    public boolean Validate(LocalComment entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("LocalComment entity is null");

        // Non Nullable: PK,  attachedTrackedEntity (FK), important
        return Validate(entity, "TrackedEntityId", entity.getTrackedEntityId()) &&
               Validate(entity, "AttachedTrackedEntityId", entity.getAttachedTrackedEntityId()) &&
               Validate(entity, "Important", entity.getImportant());
    }
    public boolean Validate(SearchFilter entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("SearchFilter entity is null");

        return Validate(entity, "Id", entity.getId());
    }
    public boolean Validate(ServiceRunner entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("ServiceRunner entity is null");

        // Non Nullable: PK,  videoMetadata, videoComments, videoLiveChats, videoDownload,
        //                videoDownloadAudioOnly, channelVideoList, averageTimeSeconds, attemptCount
        //
        return Validate(entity, "TrackedEntityId", entity.getTrackedEntityId()) &&
                Validate(entity, "ServiceRunnerTypeId", entity.getServiceRunnerTypeId()) &&
                Validate(entity, "AverageTimeSeconds", entity.getAverageTimeSeconds()) &&
                Validate(entity, "AttemptCount", entity.getAttemptCount());
    }
    public boolean Validate(ServiceRunnerLog entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("ServiceRunnerLog entity is null");

        // Non Nullable: PK,  ServiceRunnerId, Result, ResultMessage, ServiceCompletedTime, ServiceRunTime
        //
        return Validate(entity, "Id", entity.getId()) &&
                Validate(entity, "ServiceRunnerId", entity.getServiceRunnerId()) &&
                Validate(entity, "Result", entity.getResult()) &&
                Validate(entity, "ResultMessage", entity.getResultMessage()) &&
                Validate(entity, "ServiceCompletedTime", entity.getServiceCompletedTime()) &&
                Validate(entity, "ServiceRunTime", entity.getServiceRunTime());
    }
    public boolean Validate(ServiceRunnerType entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("ServiceRunnerType entity is null");

        // Non Nullable: PK, Name, Description
        //
        return Validate(entity, "Id", entity.getId()) &&
                Validate(entity, "Name", entity.getName()) &&
                Validate(entity, "Description", entity.getDescription());
    }
    public boolean Validate(YoutubeUser entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeUser entity is null");

        // Non Nullable:  (PK Base), name, verified
        return Validate(entity, "OnlineEntityId", entity.getOnlineEntityId()) &&
                Validate(entity, "Name", entity.getName()) &&
                Validate(entity, "Verified", entity.getVerified());
    }
    public boolean Validate(UserGroup entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("UserGroup entity is null");

        // Non Nullable:  (PK Base), name
        return Validate(entity, "TrackedEntityId", entity.getTrackedEntityId()) &&
                Validate(entity, "Name", entity.getName());
    }
    public boolean Validate(YoutubeUserChannelMap entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeUserChannelMap entity is null");

        // Non Nullable:  All fields and FK's
        return Validate(entity, "Id", entity.getId()) &&
                Validate(entity, "ChannelId", entity.getChannelId()) &&
                Validate(entity, "UserId", entity.getUserId());
    }
    public boolean Validate(UserGroupUserMap entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("UserGroupUserMap entity is null");

        // Non Nullable:  All fields and FK's
        return Validate(entity, "Id", entity.getId()) &&
                Validate(entity, "UserGroupId", entity.getUserGroupId()) &&
                Validate(entity, "UserId", entity.getUserId());
    }
    public boolean Validate(YoutubeComment entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeComment entity is null");

        // Non Nullable:  (PK Base) (userId, channelId, videoId) (and all FK's)
        return Validate(entity, "OnlineEntityId", entity.getOnlineEntityId()) &&
                Validate(entity, "ChannelId", entity.getChannelId()) &&
                Validate(entity, "UserId", entity.getUserId()) &&
                Validate(entity, "VideoId", entity.getVideoId()) &&
                Validate(entity, "Text", entity.getText());
    }

    public boolean Validate(YoutubeCommentHistorical entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeCommentHistorical entity is null");

        // Non Nullable:  YoutubeComment (FK)
        return Validate(entity, "TrackedEntityId", entity.getTrackedEntityId()) &&
                Validate(entity, "CommentId", entity.getCommentId()) &&
                Validate(entity, "Text", entity.getText());
    }

    public boolean Validate(YoutubeChannel entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeChannel entity is null");

        return Validate(entity, "OnlineEntityId", entity.getOnlineEntityId()) &&
                Validate(entity, "Title", entity.getTitle());
    }

    public boolean Validate(YoutubeVideo entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeVideo entity is null");

        // Non Nullable:  (PK Base), YoutubeChannel (FK)
        return Validate(entity, "OnlineEntityId", entity.getOnlineEntityId()) &&
                Validate(entity, "ChannelId", entity.getChannelId());
    }

    public boolean Validate(YoutubeVideoExtension entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeVideoExtension entity is null");

        // Non Nullable:  (PK Base), videoId (as PK, and FK)
        return Validate(entity, "VideoId", entity.getVideoId());
    }

    public boolean Validate(YoutubeChat entity)
    {
        if (entity == null)
            throw new IllegalArgumentException("YoutubeChat entity is null");

        // Non-Nullable: (PK Base),  YoutubeVideo (FK), userSimpleName, message
        return Validate(entity, "OnlineEntityId", entity.getOnlineEntityId()) &&
                Validate(entity, "UserSimpleName", entity.getUserSimpleName()) &&
                Validate(entity, "Message", entity.getMessage());
    }

    private boolean ValidateOnlineEntity(OnlineEntity entity)
    {
        // Non Nullable:  trackedEntityId, unread, important, suspicious, malicious
        //
        return Validate(entity, "TrackedEntityId", entity.getTrackedEntityId()) &&
                Validate(entity, "Unread", entity.getUnread()) &&
                Validate(entity, "Suspicious", entity.getSuspicious()) &&
                Validate(entity, "Malicious", entity.getMalicious()) &&
                Validate(entity, "Important", entity.getImportant());
    }

    private boolean ValidateTrackedEntity(TrackedEntity entity)
    {
        // Non Nullable:  id, dateCreated, dateModified, apiCreated, hashValue
        //
        return Validate(entity, "Id", entity.getId()) &&
                Validate(entity, "DateCreated", entity.getDateCreated()) &&
                Validate(entity, "DateModified", entity.getDateModified()) &&
                Validate(entity, "ApiCreated", entity.getApiCreated()) &&
                Validate(entity, "HashValue", entity.getHashValue());
    }

    private boolean Validate(Object entity, String property, Boolean value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s (Boolean) value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean Validate(Object entity, String property, Integer value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s (Integer) value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean Validate(Object entity, String property, Double value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s (Double) value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean Validate(Object entity, String property, Instant value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean Validate(Object entity, String property, String value)
    {
        if (value == null || value.isBlank())
        {
            this.validationMessage = String.format("%1s %2s value is null or invalid", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
}
