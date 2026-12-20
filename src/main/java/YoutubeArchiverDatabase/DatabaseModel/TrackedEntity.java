package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "trackedentity", schema = "youtubearchiver")
public class TrackedEntity extends YoutubeArchiverEntityBase
{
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

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true)
    public String id;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(required = true)
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DataColumn(required = true)
    public Instant dateModified;

    @Column(name = "dateDeleted")
    @DataColumn(required = true)
    public Instant dateDeleted;

    @Column(name = "apiCreated", nullable = false)
    @DataColumn(required = true)
    public Boolean apiCreated;

    @Column(name = "hashValue", nullable = false, length = 1000)
    @DataColumn(required = true)
    public String hashValue;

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