package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Immutable
@Table(name = "video", schema = "youtubearchiver")
public class Video extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "unread", nullable = false)
    private Boolean unread;

    @Column(name = "important", nullable = false)
    private Boolean important;

    @Column(name = "suspicious", nullable = false)
    private Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    private Boolean malicious;

    @Column(name = "dateCreated", nullable = false)
    private Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    private Instant dateModified;

    @Column(name = "dateDeleted")
    private Instant dateDeleted;

    @Column(name = "apiCreated", nullable = false)
    private Boolean apiCreated;

    @Column(name = "hashValue", nullable = false, length = 1000)
    private String hashValue;

    @Column(name = "channelId", nullable = false, length = 100)
    private String channelId;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "imageURL", length = 3000)
    private String imageURL;

    @Column(name = "duration")
    private LocalTime duration;

    @Column(name = "viewCount")
    private Integer viewCount;

    @Column(name = "likeCount")
    private Integer likeCount;

    @Column(name = "commentCount")
    private Integer commentCount;

    @Column(name = "isLive")
    private Boolean isLive;

    @Column(name = "wasLive")
    private Boolean wasLive;

    @Column(name = "isDownloaded")
    private Boolean isDownloaded;

    @Column(name = "isAudioOnlyDownload")
    private Boolean isAudioOnlyDownload;

    @Column(name = "formatExtension", length = 30)
    private String formatExtension;

    @Column(name = "fullTitle", length = 300)
    private String fullTitle;

    @Column(name = "fileName", length = 300)
    private String fileName;

    @Column(name = "description", length = 10000)
    private String description;

    public Video()
    {}


    public String getId()
    {
        return id;
    }

    public Boolean getUnread()
    {
        return unread;
    }

    public Boolean getImportant()
    {
        return important;
    }

    public Boolean getSuspicious()
    {
        return suspicious;
    }

    public Boolean getMalicious()
    {
        return malicious;
    }

    public Instant getDateCreated()
    {
        return dateCreated;
    }

    public Instant getDateModified()
    {
        return dateModified;
    }

    public Instant getDateDeleted()
    {
        return dateDeleted;
    }

    public Boolean getApiCreated()
    {
        return apiCreated;
    }

    public String getHashValue()
    {
        return hashValue;
    }

    public String getChannelId()
    {
        return channelId;
    }

    public String getTitle()
    {
        return title;
    }

    public String getImageURL()
    {
        return imageURL;
    }

    public LocalTime getDuration()
    {
        return duration;
    }

    public Integer getViewCount()
    {
        return viewCount;
    }

    public Integer getLikeCount()
    {
        return likeCount;
    }

    public Integer getCommentCount()
    {
        return commentCount;
    }

    public Boolean getIsLive()
    {
        return isLive;
    }

    public Boolean getWasLive()
    {
        return wasLive;
    }

    public Boolean getIsDownloaded()
    {
        return isDownloaded;
    }

    public Boolean getIsAudioOnlyDownload()
    {
        return isAudioOnlyDownload;
    }

    public String getFormatExtension()
    {
        return formatExtension;
    }

    public String getFullTitle()
    {
        return fullTitle;
    }

    public String getFileName()
    {
        return fileName;
    }

    public String getDescription()
    {
        return description;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.id;
    }

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.id = primaryId;
    }

    /// Returns the OnlineEntity (Base) associated with this entity hierarchy
    @Override
    public OnlineEntity GetOnlineEntity()
    {
        return null;
    }

    /// Returns the TrackedEntity (Base) associated with this entity hierarchy
    @Override
    public TrackedEntity GetTrackedEntity()
    {
        return null;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.title;
    }

    /// Returns true if the entity is (not) an OnlineEntity (remote)
    @Override
    public boolean isLocal()
    {
        return !this.apiCreated;
    }

    @Override
    public void setDateCreated(Instant value)
    {
    }

    @Override
    public void setDateModified(Instant value)
    {
    }

    @Override
    public void setDateDeleted(Instant value)
    {
    }

    @Override
    public void setApiCreated(Boolean value)
    {
    }

    @Override
    public void setHashValue(String value)
    {
    }
}