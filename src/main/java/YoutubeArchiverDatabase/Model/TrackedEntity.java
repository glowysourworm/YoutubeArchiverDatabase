package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "trackedentity", schema = "youtubearchiver")
public class TrackedEntity extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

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

    public TrackedEntity()
    {
        this.dateCreated =  Instant.now();
        this.dateModified = Instant.now();
        this.dateDeleted = null;
        this.apiCreated = false;
        this.hashValue = "";
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public Instant getDateCreated()
    {
        return dateCreated;
    }

    public void setDateCreated(Instant dateCreated)
    {
        this.dateCreated = dateCreated;
    }

    public Instant getDateModified()
    {
        return dateModified;
    }

    public void setDateModified(Instant dateModified)
    {
        this.dateModified = dateModified;
    }

    public Instant getDateDeleted()
    {
        return dateDeleted;
    }

    public void setDateDeleted(Instant dateDeleted)
    {
        this.dateDeleted = dateDeleted;
    }

    public Boolean getApiCreated()
    {
        return apiCreated;
    }

    public void setApiCreated(Boolean apiCreated)
    {
        this.apiCreated = apiCreated;
    }

    public String getHashValue()
    {
        return hashValue;
    }

    public void setHashValue(String hashValue)
    {
        this.hashValue = hashValue;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getId();
    }

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.setId(primaryId);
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
        return this;
    }

    @Override
    public String GetName()
    {
        return this.getId();
    }

    @Override
    public boolean isLocal()
    {
        return true;
    }
}