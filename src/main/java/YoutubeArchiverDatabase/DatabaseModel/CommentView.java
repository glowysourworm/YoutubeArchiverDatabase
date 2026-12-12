package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "commentview", schema = "youtubearchiver")
public class CommentView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "parentId", length = 100)
    private String parentId;

    @Column(name = "userId", nullable = false, length = 100)
    private String userId;

    @Column(name = "channelId", nullable = false, length = 100)
    private String channelId;

    @Column(name = "videoId", nullable = false, length = 100)
    private String videoId;

    @Column(name = "text", length = 10000)
    private String text;

    @Column(name = "unread", nullable = false)
    private Boolean unread;

    @Column(name = "important", nullable = false)
    private Boolean important;

    @Column(name = "suspicious", nullable = false)
    private Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    private Boolean malicious;

    @Column(name = "dateDeletedOnline")
    private Instant dateDeletedOnline;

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

    public String getParentId()
    {
        return parentId;
    }

    public String getUserId()
    {
        return userId;
    }

    public String getChannelId()
    {
        return channelId;
    }

    public String getVideoId()
    {
        return videoId;
    }

    public String getText()
    {
        return text;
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

    public Instant getDateDeletedOnline()
    {
        return dateDeletedOnline;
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