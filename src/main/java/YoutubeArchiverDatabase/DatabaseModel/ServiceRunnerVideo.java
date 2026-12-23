package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "servicerunnervideo", schema = "youtubearchiver")
public class ServiceRunnerVideo extends YoutubeArchiverEntityBase
{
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
    @Column(name = "videoFormatId", nullable = false, length = 20)
    @DataColumn(required = true, calculateHash = true)
    public String videoFormatId;

    @Column(name = "subtitleLanguage", nullable = false, length = 20)
    @DataColumn(required = true, calculateHash = true)
    public String subtitleLanguage;

    @Column(name = "subtitleFormat", nullable = false, length = 20)
    @DataColumn(required = true, calculateHash = true)
    public String subtitleFormat;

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