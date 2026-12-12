package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "servicerunnerlog", schema = "youtubearchiver")
public class ServiceRunnerLog extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "serviceRunnerId", nullable = false)
    private String serviceRunnerId;

    @Column(name = "serviceRunTime", nullable = false)
    private Instant serviceRunTime;

    @ColumnDefault("b'0'")
    @Column(name = "result", nullable = false)
    private Boolean result;

    @ColumnDefault("'0'")
    @Column(name = "resultMessage", nullable = false, length = 1000)
    private String resultMessage;

    @Column(name = "serviceCompletedTime", nullable = false)
    private Instant serviceCompletedTime;

    public ServiceRunnerLog()
    {
        this.id = UUID.randomUUID().toString();
        this.serviceRunnerId = null;
        this.serviceRunTime = null;
        this.result = false;
        this.resultMessage = null;
        this.serviceCompletedTime = null;
    }

    public String getId()
    {
        return id;
    }
    public void setId(String id)
    {
        this.id = id;
    }

    public String getServiceRunnerId()
    {
        return serviceRunnerId;
    }
    public void setServiceRunnerId(String serviceRunnerId)
    {
        this.serviceRunnerId = serviceRunnerId;
    }

    public Instant getServiceRunTime()
    {
        return serviceRunTime;
    }
    public void setServiceRunTime(Instant serviceRunTime)
    {
        this.serviceRunTime = serviceRunTime;
    }

    public Boolean getResult()
    {
        return result;
    }
    public void setResult(Boolean result)
    {
        this.result = result;
    }

    public String getResultMessage()
    {
        return resultMessage;
    }
    public void setResultMessage(String resultMessage)
    {
        this.resultMessage = resultMessage;
    }
    public Instant getServiceCompletedTime()
    {
        return serviceCompletedTime;
    }
    public void setServiceCompletedTime(Instant serviceCompletedTime)
    {
        this.serviceCompletedTime = serviceCompletedTime;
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