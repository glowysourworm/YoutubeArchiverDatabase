package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalTime;

@Entity
@Table(name = "youtubevideoextension", schema = "youtubearchiver")
public class YoutubeVideoExtension extends YoutubeArchiverEntityBase
{
    public YoutubeVideoExtension()
    {

    }

    @Id
    @Column(name = "videoId", nullable = false, length = 100)
    private String videoId;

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

    @Column(name = "categories", length = 1000)
    private String categories;
    @Column(name = "tags", length = 1000)
    private String tags;
    @Column(name = "liveStatus", length = 50)
    private String liveStatus;
    @Column(name = "formatId", length = 20)
    private String formatId;
    @Column(name = "formatName", length = 100)
    private String formatName;
    @Column(name = "mediaFileName", length = 300)
    private String mediaFileName;
    @Column(name = "descriptionFileName", length = 300)
    private String descriptionFileName;
    @Column(name = "formatsFileName", length = 300)
    private String formatsFileName;
    @Column(name = "subtitlesFileName", length = 300)
    private String subtitlesFileName;

    public String getVideoId()
    {
        return videoId;
    }

    public void setVideoId(String videoId)
    {
        this.videoId = videoId;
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

    public String getCategories()
    {
        return categories;
    }
    public void setCategories(String categories)
    {
        this.categories = categories;
    }
    public String getTags()
    {
        return tags;
    }
    public void setTags(String tags)
    {
        this.tags = tags;
    }
    public String getLiveStatus()
    {
        return liveStatus;
    }
    public void setLiveStatus(String liveStatus)
    {
        this.liveStatus = liveStatus;
    }
    public String getFormatId()
    {
        return formatId;
    }
    public void setFormatId(String formatId)
    {
        this.formatId = formatId;
    }
    public String getFormatName()
    {
        return formatName;
    }
    public void setFormatName(String formatName)
    {
        this.formatName = formatName;
    }
    public String getMediaFileName()
    {
        return mediaFileName;
    }
    public void setMediaFileName(String mediaFileName)
    {
        this.mediaFileName = mediaFileName;
    }
    public String getDescriptionFileName()
    {
        return descriptionFileName;
    }
    public void setDescriptionFileName(String descriptionFileName)
    {
        this.descriptionFileName = descriptionFileName;
    }
    public String getFormatsFileName()
    {
        return formatsFileName;
    }
    public void setFormatsFileName(String formatsFileName)
    {
        this.formatsFileName = formatsFileName;
    }
    public String getSubtitlesFileName()
    {
        return subtitlesFileName;
    }
    public void setSubtitlesFileName(String subtitlesFileName)
    {
        this.subtitlesFileName = subtitlesFileName;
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

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getFullTitle();
    }
}