package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "onlineentity", schema = "youtubearchiver")
public class OnlineEntity extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trackedEntityId", nullable = false)
    private TrackedEntity trackedentity;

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
        this.trackedentity = new TrackedEntity();
        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
        this.dateDeletedOnline = null;
    }

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public TrackedEntity getTrackedentity()
    {
        return trackedentity;
    }

    public void setTrackedentity(TrackedEntity trackedentity)
    {
        this.trackedentity = trackedentity;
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

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.trackedEntityId = primaryId;
        this.trackedentity.SetId(primaryId);
    }

    /// Returns the OnlineEntity (Base) associated with this entity hierarchy
    @Override
    public OnlineEntity GetOnlineEntity()
    {
        return this;
    }

    /// Returns the TrackedEntity (Base) associated with this entity hierarchy
    @Override
    public TrackedEntity GetTrackedEntity()
    {
        return this.trackedentity;
    }

    @Override
    public String GetName()
    {
        return this.getTrackedEntityId();
    }

    @Override
    public boolean isLocal()
    {
        return false;
    }

    @Override
    public Instant getDateCreated()
    {
        return this.trackedentity.getDateCreated();
    }

    @Override
    public Instant getDateModified()
    {
        return this.trackedentity.getDateModified();
    }

    @Override
    public Instant getDateDeleted()
    {
        return this.trackedentity.getDateDeleted();
    }

    @Override
    public Boolean getApiCreated()
    {
        return this.trackedentity.getApiCreated();
    }

    @Override
    public String getHashValue()
    {
        return this.trackedentity.getHashValue();
    }

    @Override
    public void setDateCreated(Instant value)
    {
        this.trackedentity.setDateCreated(value);
    }

    @Override
    public void setDateModified(Instant value)
    {
        this.trackedentity.setDateModified(value);
    }

    @Override
    public void setDateDeleted(Instant value)
    {
        this.trackedentity.setDateDeleted(value);
    }

    @Override
    public void setApiCreated(Boolean value)
    {
        this.trackedentity.setApiCreated(value);
    }

    @Override
    public void setHashValue(String value)
    {
        this.trackedentity.setHashValue(value);
    }
}