package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "servicerunner", schema = "youtubearchiver")
public class ServiceRunner extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @Column(name = "averageTimeSeconds", nullable = false)
    private Double averageTimeSeconds;

    @Column(name = "attemptCount", nullable = false)
    private Integer attemptCount;

    @ColumnDefault("''")
    @Column(name = "serviceRunnerTypeId", nullable = false)
    private String serviceRunnerTypeId;

    @Lob
    @Column(name = "configuration", nullable = false)
    private String configuration;

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public Double getAverageTimeSeconds()
    {
        return averageTimeSeconds;
    }

    public void setAverageTimeSeconds(Double averageTimeSeconds)
    {
        this.averageTimeSeconds = averageTimeSeconds;
    }

    public Integer getAttemptCount()
    {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount)
    {
        this.attemptCount = attemptCount;
    }
    public String getServiceRunnerTypeId()
    {
        return serviceRunnerTypeId;
    }
    public void setServiceRunnerTypeId(String serviceRunnerTypeId)
    {
        this.serviceRunnerTypeId = serviceRunnerTypeId;
    }
    public String getConfiguration()
    {
        return configuration;
    }
    public void setConfiguration(String configuration)
    {
        this.configuration = configuration;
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