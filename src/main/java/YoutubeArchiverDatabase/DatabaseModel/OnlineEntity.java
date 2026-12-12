package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "onlineentity", schema = "youtubearchiver")
public class OnlineEntity extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @Column(name = "unread", nullable = false)
    private Boolean unread;

    @Column(name = "dateDeletedOnline")
    private Instant dateDeletedOnline;

    @Column(name = "important", nullable = false)
    private Boolean important;

    @Column(name = "suspicious", nullable = false)
    private Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    private Boolean malicious;

    public OnlineEntity()
    {
        this.trackedEntityId = UUID.randomUUID().toString();
        this.unread = false;
        this.dateDeletedOnline = null;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
    }

    public OnlineEntity(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
        this.unread = false;
        this.dateDeletedOnline = null;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
    }

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public Boolean getUnread()
    {
        return unread;
    }

    public void setUnread(Boolean unread)
    {
        this.unread = unread;
    }

    public Instant getDateDeletedOnline()
    {
        return dateDeletedOnline;
    }

    public void setDateDeletedOnline(Instant dateDeletedOnline)
    {
        this.dateDeletedOnline = dateDeletedOnline;
    }

    public Boolean getImportant()
    {
        return important;
    }

    public void setImportant(Boolean important)
    {
        this.important = important;
    }

    public Boolean getSuspicious()
    {
        return suspicious;
    }

    public void setSuspicious(Boolean suspicious)
    {
        this.suspicious = suspicious;
    }

    public Boolean getMalicious()
    {
        return malicious;
    }

    public void setMalicious(Boolean malicious)
    {
        this.malicious = malicious;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getTrackedEntityId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getTrackedEntityId();
    }
}