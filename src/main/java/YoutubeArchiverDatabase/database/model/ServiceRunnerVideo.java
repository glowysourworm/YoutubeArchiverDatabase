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
@Table(name = "servicerunnervideo", schema = "youtubearchiver")
public class ServiceRunnerVideo extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public ServiceRunnerVideo()
    {
        this.id = UUID.randomUUID().toString();
        this.videoId = null;                                // Required (FK)
        this.attemptFrequencySeconds = (int) Duration.ofDays(1).toSeconds();
        this.averageTimeSeconds = 0.0;
        this.attemptCount = 0;
        this.attemptRetryCount = 0;
        this.attemptMaxRetries = 5;
        this.includeComments = false;
        this.includeMediaFile = false;
        this.includeSubtitles = false;
        this.includeLiveChat = false;
        this.includeDescription = false;
        this.includeFormats = false;
        this.audioOnly = false;
        this.embedSubtitles = false;

        // Nullable
        this.videoFormatId = null;
        this.subtitleFormat = null;
        this.subtitleLanguage = null;
        this.lastRunDate = null;
        this.lastResultMessage = null;
        this.lastRunDate = null;
        this.lastRunTime = null;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "videoId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String videoId;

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

    @Column(name = "includeComments", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeComments;

    @Column(name = "includeDescription", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeDescription;

    @Column(name = "includeLiveChat", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeLiveChat;

    @Column(name = "includeFormats", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeFormats;

    @Column(name = "includeSubtitles", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeSubtitles;

    @Column(name = "includeMediaFile", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean includeMediaFile;

    @Column(name = "audioOnly", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean audioOnly;

    @Column(name = "embedSubtitles", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean embedSubtitles;

    @ColumnDefault("''")
    @Column(name = "videoFormatId", length = 20)
    @DataColumn(required = false, calculateHash = true)
    public String videoFormatId;

    @Column(name = "subtitleLanguage", length = 20)
    @DataColumn(required = false, calculateHash = true)
    public String subtitleLanguage;

    @Column(name = "subtitleFormat", length = 20)
    @DataColumn(required = false, calculateHash = true)
    public String subtitleFormat;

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