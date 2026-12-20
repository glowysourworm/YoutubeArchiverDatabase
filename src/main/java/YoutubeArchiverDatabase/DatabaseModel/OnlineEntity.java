package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "onlineentity", schema = "youtubearchiver")
public class OnlineEntity extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    @DataColumn(required = true)
    public String trackedEntityId;

    @Column(name = "unread", nullable = false)
    @DataColumn(required = true)
    public Boolean unread;

    @Column(name = "dateDeletedOnline")
    @DataColumn(required = false)
    public Instant dateDeletedOnline;

    @Column(name = "important", nullable = false)
    @DataColumn(required = true)
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DataColumn(required = true)
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DataColumn(required = true)
    public Boolean malicious;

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

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.trackedEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.trackedEntityId;
    }
}