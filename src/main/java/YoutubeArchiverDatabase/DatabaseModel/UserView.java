package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "userview", schema = "youtubearchiver")
public class UserView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "userIconURL", length = 3000)
    private String userIconURL;

    @Column(name = "verified", nullable = false)
    private Boolean verified;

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
    @Column(name = "owned")
    private Boolean owned;
    @Column(name = "subscribed")
    private Boolean subscribed;

    public String getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public String getUserIconURL()
    {
        return userIconURL;
    }

    public Boolean getVerified()
    {
        return verified;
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
    public Boolean getOwned()
    {
        return owned;
    }
    public void setOwned(Boolean owned)
    {
        this.owned = owned;
    }
    public Boolean getSubscribed()
    {
        return subscribed;
    }
    public void setSubscribed(Boolean subscribed)
    {
        this.subscribed = subscribed;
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
        return this.name;
    }
}