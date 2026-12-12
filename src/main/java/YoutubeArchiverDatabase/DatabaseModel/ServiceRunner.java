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

    @Column(name = "targetId", nullable = false)
    private String targetId;
    @Column(name = "attemptFrequencySeconds", nullable = false)
    private Integer attemptFrequencySeconds;
    @Column(name = "includeComments", nullable = false)
    private Boolean includeComments;
    @Column(name = "includeDescription", nullable = false)
    private Boolean includeDescription;
    @Column(name = "includeLiveChat", nullable = false)
    private Boolean includeLiveChat;
    @Column(name = "includeFormats", nullable = false)
    private Boolean includeFormats;
    @Column(name = "includeSubtitles", nullable = false)
    private Boolean includeSubtitles;
    @Column(name = "includeMediaFile", nullable = false)
    private Boolean includeMediaFile;
    @Column(name = "audioOnly", nullable = false)
    private Boolean audioOnly;
    @Column(name = "embedSubtitles", nullable = false)
    private Boolean embedSubtitles;
    @ColumnDefault("''")
    @Column(name = "videoFormatId", nullable = false, length = 20)
    private String videoFormatId;
    @Column(name = "subtitleLanguage", nullable = false, length = 20)
    private String subtitleLanguage;
    @Column(name = "subtitleFormat", nullable = false, length = 20)
    private String subtitleFormat;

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
    public String getTargetId()
    {
        return targetId;
    }
    public void setTargetId(String targetId)
    {
        this.targetId = targetId;
    }
    public Integer getAttemptFrequencySeconds()
    {
        return attemptFrequencySeconds;
    }
    public void setAttemptFrequencySeconds(Integer attemptFrequencySeconds)
    {
        this.attemptFrequencySeconds = attemptFrequencySeconds;
    }
    public Boolean getIncludeComments()
    {
        return includeComments;
    }
    public void setIncludeComments(Boolean includeComments)
    {
        this.includeComments = includeComments;
    }
    public Boolean getIncludeDescription()
    {
        return includeDescription;
    }
    public void setIncludeDescription(Boolean includeDescription)
    {
        this.includeDescription = includeDescription;
    }
    public Boolean getIncludeLiveChat()
    {
        return includeLiveChat;
    }
    public void setIncludeLiveChat(Boolean includeLiveChat)
    {
        this.includeLiveChat = includeLiveChat;
    }
    public Boolean getIncludeFormats()
    {
        return includeFormats;
    }
    public void setIncludeFormats(Boolean includeFormats)
    {
        this.includeFormats = includeFormats;
    }
    public Boolean getIncludeSubtitles()
    {
        return includeSubtitles;
    }
    public void setIncludeSubtitles(Boolean includeSubtitles)
    {
        this.includeSubtitles = includeSubtitles;
    }
    public Boolean getIncludeMediaFile()
    {
        return includeMediaFile;
    }
    public void setIncludeMediaFile(Boolean includeMediaFile)
    {
        this.includeMediaFile = includeMediaFile;
    }
    public Boolean getAudioOnly()
    {
        return audioOnly;
    }
    public void setAudioOnly(Boolean audioOnly)
    {
        this.audioOnly = audioOnly;
    }
    public Boolean getEmbedSubtitles()
    {
        return embedSubtitles;
    }
    public void setEmbedSubtitles(Boolean embedSubtitles)
    {
        this.embedSubtitles = embedSubtitles;
    }
    public String getVideoFormatId()
    {
        return videoFormatId;
    }
    public void setVideoFormatId(String videoFormatId)
    {
        this.videoFormatId = videoFormatId;
    }
    public String getSubtitleLanguage()
    {
        return subtitleLanguage;
    }
    public void setSubtitleLanguage(String subtitleLanguage)
    {
        this.subtitleLanguage = subtitleLanguage;
    }
    public String getSubtitleFormat()
    {
        return subtitleFormat;
    }
    public void setSubtitleFormat(String subtitleFormat)
    {
        this.subtitleFormat = subtitleFormat;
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