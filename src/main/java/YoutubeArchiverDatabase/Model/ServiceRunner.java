package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "servicerunner", schema = "youtubearchiver")
public class ServiceRunner extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @Column(name = "videoMetadata", nullable = false)
    private Boolean videoMetadata;

    @Column(name = "videoComments", nullable = false)
    private Boolean videoComments;

    @Column(name = "videoLiveChats", nullable = false)
    private Boolean videoLiveChats;

    @Column(name = "videoDownload", nullable = false)
    private Boolean videoDownload;

    @Column(name = "videoDownloadAudioOnly", nullable = false)
    private Boolean videoDownloadAudioOnly;

    @Column(name = "channelVideoList", nullable = false)
    private Boolean channelVideoList;

    @Column(name = "averageTimeSeconds", nullable = false)
    private Double averageTimeSeconds;

    @Column(name = "attemptCount", nullable = false)
    private Integer attemptCount;

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public Boolean getVideoMetadata()
    {
        return videoMetadata;
    }

    public void setVideoMetadata(Boolean videoMetadata)
    {
        this.videoMetadata = videoMetadata;
    }

    public Boolean getVideoComments()
    {
        return videoComments;
    }

    public void setVideoComments(Boolean videoComments)
    {
        this.videoComments = videoComments;
    }

    public Boolean getVideoLiveChats()
    {
        return videoLiveChats;
    }

    public void setVideoLiveChats(Boolean videoLiveChats)
    {
        this.videoLiveChats = videoLiveChats;
    }

    public Boolean getVideoDownload()
    {
        return videoDownload;
    }

    public void setVideoDownload(Boolean videoDownload)
    {
        this.videoDownload = videoDownload;
    }

    public Boolean getVideoDownloadAudioOnly()
    {
        return videoDownloadAudioOnly;
    }

    public void setVideoDownloadAudioOnly(Boolean videoDownloadAudioOnly)
    {
        this.videoDownloadAudioOnly = videoDownloadAudioOnly;
    }

    public Boolean getChannelVideoList()
    {
        return channelVideoList;
    }

    public void setChannelVideoList(Boolean channelVideoList)
    {
        this.channelVideoList = channelVideoList;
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