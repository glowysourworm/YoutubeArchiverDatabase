package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "localcommentview", schema = "youtubearchiver")
public class LocalCommentView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "attachedTrackedEntityId", nullable = false, length = 100)
    private String attachedTrackedEntityId;

    @Column(name = "important", nullable = false)
    private Boolean important;

    @Column(name = "text", length = 10000)
    private String text;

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

    public String getAttachedTrackedEntityId()
    {
        return attachedTrackedEntityId;
    }

    public Boolean getImportant()
    {
        return important;
    }

    public String getText()
    {
        return text;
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

    @Override
    public Boolean getSuspicious()
    {
        return false;
    }

    @Override
    public Boolean getMalicious()
    {
        return false;
    }

    @Override
    public Instant getDateDeletedOnline()
    {
        return null;
    }
    @Override
    public Boolean getUnread()
    {
        return false;
    }
}