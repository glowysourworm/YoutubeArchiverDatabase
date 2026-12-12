package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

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
        this.id = UUID.randomUUID().toString();
        this.dateCreated = Instant.now();
        this.dateModified = Instant.now();
        this.dateDeleted = null;
        this.apiCreated = false;
        this.hashValue = "";
    }

    public TrackedEntity(String id)
    {
        this.id = id;
        this.dateCreated = Instant.now();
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

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getId();
    }
}