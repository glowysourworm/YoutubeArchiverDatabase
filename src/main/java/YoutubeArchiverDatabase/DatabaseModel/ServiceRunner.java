package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "servicerunner", schema = "youtubearchiver")
public class ServiceRunner extends YoutubeArchiverEntityBase
{
    public ServiceRunner()
    {
        this.trackedEntityId = UUID.randomUUID().toString();
        this.serviceRunnerTypeId = UUID.randomUUID().toString();
        this.videoFormatId = "";
        this.targetId = UUID.randomUUID().toString();
        this.subtitleFormat = "";
        this.subtitleLanguage = "";
        this.attemptFrequencySeconds = 43200;                       // 12 hours
        this.attemptRetryCount = 0;
        this.attemptMaxRetries = 5;
        this.averageTimeSeconds = 0.0;
        this.attemptCount = 0;
        this.includeComments= true;
        this.includeDescription = true;
        this.includeFormats = true;
        this.includeLiveChat = true;
        this.includeMediaFile = false;
        this.includeSubtitles = true;
        this.audioOnly = false;
        this.embedSubtitles = false;
    }

    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String trackedEntityId;

    @Column(name = "averageTimeSeconds", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Double averageTimeSeconds;

    @Column(name = "attemptCount", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptCount;

    @ColumnDefault("''")
    @Column(name = "serviceRunnerTypeId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String serviceRunnerTypeId;

    @Column(name = "targetId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String targetId;

    @Column(name = "attemptFrequencySeconds", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptFrequencySeconds;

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
    @Column(name = "videoFormatId", nullable = false, length = 20)
    @DataColumn(required = true, calculateHash = true)
    public String videoFormatId;

    @Column(name = "subtitleLanguage", nullable = false, length = 20)
    @DataColumn(required = true, calculateHash = true)
    public String subtitleLanguage;

    @Column(name = "subtitleFormat", nullable = false, length = 20)
    @DataColumn(required = true, calculateHash = true)
    public String subtitleFormat;

    @Column(name = "attemptRetryCount", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptRetryCount;

    @Column(name = "attemptMaxRetries", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Integer attemptMaxRetries;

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