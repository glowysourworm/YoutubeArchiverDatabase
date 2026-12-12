package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "livechatview", schema = "youtubearchiver")
public class LiveChatView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "videoId", nullable = false, length = 100)
    private String videoId;

    @Column(name = "userChannelId", length = 100)
    private String userChannelId;

    @Column(name = "userSimpleName", nullable = false, length = 100)
    private String userSimpleName;

    @Column(name = "userImageUrl", length = 3000)
    private String userImageUrl;

    @Column(name = "postedTimestamp")
    private Instant postedTimestamp;

    @Column(name = "videoTimestamp")
    private Instant videoTimestamp;

    @Column(name = "message", nullable = false, length = 300)
    private String message;

    @Column(name = "dateDeletedOnline")
    private Instant dateDeletedOnline;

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

    public String getId()
    {
        return id;
    }

    public String getVideoId()
    {
        return videoId;
    }

    public String getUserChannelId()
    {
        return userChannelId;
    }

    public String getUserSimpleName()
    {
        return userSimpleName;
    }

    public String getUserImageUrl()
    {
        return userImageUrl;
    }

    public Instant getPostedTimestamp()
    {
        return postedTimestamp;
    }

    public Instant getVideoTimestamp()
    {
        return videoTimestamp;
    }

    public String getMessage()
    {
        return message;
    }

    public Instant getDateDeletedOnline()
    {
        return dateDeletedOnline;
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

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.id;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.id;
    }
}