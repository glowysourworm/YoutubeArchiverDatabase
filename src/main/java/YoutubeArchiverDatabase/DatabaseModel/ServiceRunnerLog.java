package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "servicerunnerlog", schema = "youtubearchiver")
public class ServiceRunnerLog extends YoutubeArchiverEntityBase
{
    public ServiceRunnerLog()
    {
        this.id = UUID.randomUUID().toString();
        this.serviceRunnerId = null;
        this.serviceRunTime = null;
        this.result = false;
        this.resultMessage = null;
        this.serviceCompletedTime = null;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "serviceRunnerId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String serviceRunnerId;

    @Column(name = "serviceRunTime", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Instant serviceRunTime;

    @ColumnDefault("b'0'")
    @Column(name = "result", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean result;

    @ColumnDefault("'0'")
    @Column(name = "resultMessage", nullable = false, length = 1000)
    @DataColumn(required = true, calculateHash = true)
    public String resultMessage;

    @Column(name = "serviceCompletedTime", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Instant serviceCompletedTime;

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