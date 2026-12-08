package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Table(name = "youtubevideoextension", schema = "youtubearchiver")
public class YoutubeVideoExtension extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "videoId", nullable = false, length = 100)
    private String videoId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "videoId", nullable = false)
    private YoutubeVideo youtubevideo;

    @Column(name = "duration")
    private LocalTime duration;

    @Column(name = "viewCount")
    private Integer viewCount;

    @Column(name = "likeCount")
    private Integer likeCount;

    @Column(name = "commentCount")
    private Integer commentCount;

    @Column(name = "isLive")
    private Boolean isLive;

    @Column(name = "wasLive")
    private Boolean wasLive;

    @Column(name = "isDownloaded")
    private Boolean isDownloaded;

    @Column(name = "isAudioOnlyDownload")
    private Boolean isAudioOnlyDownload;

    @Column(name = "formatExtension", length = 30)
    private String formatExtension;

    @Column(name = "fullTitle", length = 300)
    private String fullTitle;

    @Column(name = "fileName", length = 300)
    private String fileName;

    @Column(name = "description", length = 10000)
    private String description;

    public YoutubeVideoExtension()
    {
        this.youtubevideo = new YoutubeVideo();
    }

    public String getVideoId()
    {
        return videoId;
    }

    public void setVideoId(String videoId)
    {
        this.videoId = videoId;
    }

    public YoutubeVideo getYoutubevideo()
    {
        return youtubevideo;
    }

    public void setYoutubevideo(YoutubeVideo youtubevideo)
    {
        this.youtubevideo = youtubevideo;
    }

    public LocalTime getDuration()
    {
        return duration;
    }

    public void setDuration(LocalTime duration)
    {
        this.duration = duration;
    }

    public Integer getViewCount()
    {
        return viewCount;
    }

    public void setViewCount(Integer viewCount)
    {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount()
    {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount)
    {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount()
    {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount)
    {
        this.commentCount = commentCount;
    }

    public Boolean getIsLive()
    {
        return isLive;
    }

    public void setIsLive(Boolean isLive)
    {
        this.isLive = isLive;
    }

    public Boolean getWasLive()
    {
        return wasLive;
    }

    public void setWasLive(Boolean wasLive)
    {
        this.wasLive = wasLive;
    }

    public Boolean getIsDownloaded()
    {
        return isDownloaded;
    }

    public void setIsDownloaded(Boolean isDownloaded)
    {
        this.isDownloaded = isDownloaded;
    }

    public Boolean getIsAudioOnlyDownload()
    {
        return isAudioOnlyDownload;
    }

    public void setIsAudioOnlyDownload(Boolean isAudioOnlyDownload)
    {
        this.isAudioOnlyDownload = isAudioOnlyDownload;
    }

    public String getFormatExtension()
    {
        return formatExtension;
    }

    public void setFormatExtension(String formatExtension)
    {
        this.formatExtension = formatExtension;
    }

    public String getFullTitle()
    {
        return fullTitle;
    }

    public void setFullTitle(String fullTitle)
    {
        this.fullTitle = fullTitle;
    }

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getVideoId();
    }

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.videoId = primaryId;
        this.youtubevideo.SetId(primaryId);
    }

    /// Returns the OnlineEntity (Base) associated with this entity hierarchy
    @Override
    public OnlineEntity GetOnlineEntity()
    {
        // This is an extension table
        return null;
    }

    /// Returns the TrackedEntity (Base) associated with this entity hierarchy
    @Override
    public TrackedEntity GetTrackedEntity()
    {
        // This is an extension table
        return null;
    }

    @Override
    public String GetName()
    {
        return this.getFullTitle();
    }

    @Override
    public boolean isLocal()
    {
        return !this.youtubevideo.getApiCreated();
    }

    @Override
    public Instant getDateCreated()
    {
        return this.youtubevideo.getDateCreated();
    }

    @Override
    public Instant getDateModified()
    {
        return this.youtubevideo.getDateModified();
    }

    @Override
    public Instant getDateDeleted()
    {
        return this.youtubevideo.getDateDeleted();
    }

    @Override
    public Boolean getApiCreated()
    {
        return this.youtubevideo.getApiCreated();
    }

    @Override
    public String getHashValue()
    {
        return this.youtubevideo.getHashValue();
    }

    @Override
    public void setDateCreated(Instant value)
    {
        this.youtubevideo.setDateCreated(value);
    }

    @Override
    public void setDateModified(Instant value)
    {
        this.youtubevideo.setDateModified(value);
    }

    @Override
    public void setDateDeleted(Instant value)
    {
        this.youtubevideo.setDateDeleted(value);
    }

    @Override
    public void setApiCreated(Boolean value)
    {
        this.youtubevideo.setApiCreated(value);
    }

    @Override
    public void setHashValue(String value)
    {
        this.youtubevideo.setHashValue(value);
    }
}