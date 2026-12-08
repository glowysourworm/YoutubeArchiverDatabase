package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "servicerunner", schema = "youtubearchiver")
public class ServiceRunner extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trackedEntityId", nullable = false)
    private TrackedEntity trackedentity;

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

    public ServiceRunner()
    {
        this.trackedentity = new TrackedEntity();
        this.videoMetadata = false;
        this.videoComments = false;
        this.videoLiveChats = false;
        this.videoDownload = false;
        this.videoDownloadAudioOnly = false;
        this.channelVideoList = false;
        this.averageTimeSeconds = 0.0;
        this.attemptCount = 0;
    }

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public TrackedEntity getTrackedentity()
    {
        return trackedentity;
    }

    public void setTrackedentity(TrackedEntity trackedentity)
    {
        this.trackedentity = trackedentity;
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

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.trackedEntityId = primaryId;
        this.trackedentity.SetId(primaryId);
    }

    /// Returns the OnlineEntity (Base) associated with this entity hierarchy
    @Override
    public OnlineEntity GetOnlineEntity()
    {
        return null;
    }

    /// Returns the TrackedEntity (Base) associated with this entity hierarchy
    @Override
    public TrackedEntity GetTrackedEntity()
    {
        return this.trackedentity;
    }

    @Override
    public String GetName()
    {
        return this.getTrackedEntityId();
    }

    @Override
    public boolean isLocal()
    {
        return true;
    }

    @Override
    public Instant getDateCreated()
    {
        return this.trackedentity.getDateCreated();
    }

    @Override
    public Instant getDateModified()
    {
        return this.trackedentity.getDateModified();
    }

    @Override
    public Instant getDateDeleted()
    {
        return this.trackedentity.getDateDeleted();
    }

    @Override
    public Boolean getApiCreated()
    {
        return this.trackedentity.getApiCreated();
    }

    @Override
    public String getHashValue()
    {
        return this.trackedentity.getHashValue();
    }

    @Override
    public void setDateCreated(Instant value)
    {
        this.trackedentity.setDateCreated(value);
    }

    @Override
    public void setDateModified(Instant value)
    {
        this.trackedentity.setDateModified(value);
    }

    @Override
    public void setDateDeleted(Instant value)
    {
        this.trackedentity.setDateDeleted(value);
    }

    @Override
    public void setApiCreated(Boolean value)
    {
        this.trackedentity.setApiCreated(value);
    }

    @Override
    public void setHashValue(String value)
    {
        this.trackedentity.setHashValue(value);
    }
}