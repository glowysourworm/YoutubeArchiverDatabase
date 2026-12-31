package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "servicerunnerchannel", schema = "youtubearchiver")
public class ServiceRunnerChannel extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public ServiceRunnerChannel()
    {
        this.id = UUID.randomUUID().toString();
        this.channelId = null;                                                      // Required (FK)
        this.attemptFrequencySeconds = (int)Duration.ofDays(1).toSeconds();
        this.averageTimeSeconds = 0.0;
        this.attemptCount = 0;
        this.attemptRetryCount = 0;
        this.attemptMaxRetries = 0;
        this.includeVideoRunners = true;

        // Nullable
        this.lastResult = null;
        this.lastResultMessage = null;
        this.lastRunDate = null;
        this.lastRunTime = null;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @ColumnDefault("''")
    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String channelId;

    @Column(name = "attemptFrequencySeconds", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptFrequencySeconds;

    @Column(name = "averageTimeSeconds", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Double averageTimeSeconds;

    @Column(name = "attemptCount", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptCount;

    @Column(name = "attemptRetryCount", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptRetryCount;

    @Column(name = "attemptMaxRetries", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptMaxRetries;

    @Column(name = "includeVideoRunners", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeVideoRunners;

    @Column(name = "lastRunDate")
    @DataColumn(required = false, calculateHash = true)
    public Instant lastRunDate;

    @ColumnDefault("b'0'")
    @Column(name = "lastResult")
    @DataColumn(required = false, calculateHash = true)
    public Boolean lastResult;

    @ColumnDefault("'0'")
    @Column(name = "lastResultMessage", length = 1000)
    @DataColumn(required = false, calculateHash = true)
    public String lastResultMessage;

    @Column(name = "lastRunTime")
    @DataColumn(required = false, calculateHash = true)
    public LocalTime lastRunTime;

    @Override
    public String GetId()
    {
        return this.id;
    }
    @Override
    public String GetName()
    {
        return this.id;
    }
}