package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Immutable
@Table(name = "videoview", schema = "youtubearchiver")
public class VideoView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "unread", nullable = false)
    private Boolean unread;

    @Column(name = "important", nullable = false)
    private Boolean important;

    @Column(name = "suspicious", nullable = false)
    private Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    private Boolean malicious;

    @Column(name = "dateCreated", nullable = false)
    private Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    private Instant dateModified;

    @Column(name = "dateDeleted")
    private Instant dateDeleted;

    @Column(name = "apiCreated", nullable = false)
    private Boolean apiCreated;

    @Column(name = "hashValue", nullable = false, length = 1000)
    private String hashValue;

    @Column(name = "channelId", nullable = false, length = 100)
    private String channelId;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "imageURL", length = 3000)
    private String imageURL;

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

    @Column(name = "categories", length = 300)
    private String categories;
    @Column(name = "descriptionFileName", length = 300)
    private String descriptionFileName;
    @Column(name = "formatId", length = 20)
    private String formatId;
    @Column(name = "formatName", length = 100)
    private String formatName;
    @Column(name = "formatsFileName", length = 300)
    private String formatsFileName;
    @Column(name = "liveStatus", length = 50)
    private String liveStatus;
    @Column(name = "mediaFileName", length = 300)
    private String mediaFileName;
    @Column(name = "subtitlesFileName", length = 300)
    private String subtitlesFileName;
    @Column(name = "tags", length = 300)
    private String tags;
    @Column(name = "subscribed")
    private Boolean subscribed;
    @Column(name = "owned")
    private Boolean owned;

    public String getId()
    {
        return id;
    }

    public Boolean getUnread()
    {
        return unread;
    }

    public Boolean getImportant()
    {
        return important;
    }

    public Boolean getSuspicious()
    {
        return suspicious;
    }

    public Boolean getMalicious()
    {
        return malicious;
    }

    public Instant getDateCreated()
    {
        return dateCreated;
    }

    public Instant getDateModified()
    {
        return dateModified;
    }

    public Instant getDateDeleted()
    {
        return dateDeleted;
    }

    public Boolean getApiCreated()
    {
        return apiCreated;
    }

    public String getHashValue()
    {
        return hashValue;
    }

    public String getChannelId()
    {
        return channelId;
    }

    public String getTitle()
    {
        return title;
    }

    public String getImageURL()
    {
        return imageURL;
    }

    public LocalTime getDuration()
    {
        return duration;
    }

    public Integer getViewCount()
    {
        return viewCount;
    }

    public Integer getLikeCount()
    {
        return likeCount;
    }

    public Integer getCommentCount()
    {
        return commentCount;
    }

    public Boolean getIsLive()
    {
        return isLive;
    }

    public Boolean getWasLive()
    {
        return wasLive;
    }

    public Boolean getIsDownloaded()
    {
        return isDownloaded;
    }

    public Boolean getIsAudioOnlyDownload()
    {
        return isAudioOnlyDownload;
    }

    public String getFormatExtension()
    {
        return formatExtension;
    }

    public String getFullTitle()
    {
        return fullTitle;
    }

    public String getCategories()
    {
        return categories;
    }
    public void setCategories(String categories)
    {
        this.categories = categories;
    }
    public String getDescriptionFileName()
    {
        return descriptionFileName;
    }
    public void setDescriptionFileName(String descriptionFileName)
    {
        this.descriptionFileName = descriptionFileName;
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
    public String getFormatsFileName()
    {
        return formatsFileName;
    }
    public void setFormatsFileName(String formatsFileName)
    {
        this.formatsFileName = formatsFileName;
    }
    public String getLiveStatus()
    {
        return liveStatus;
    }
    public void setLiveStatus(String liveStatus)
    {
        this.liveStatus = liveStatus;
    }
    public String getMediaFileName()
    {
        return mediaFileName;
    }
    public void setMediaFileName(String mediaFileName)
    {
        this.mediaFileName = mediaFileName;
    }
    public String getSubtitlesFileName()
    {
        return subtitlesFileName;
    }
    public void setSubtitlesFileName(String subtitlesFileName)
    {
        this.subtitlesFileName = subtitlesFileName;
    }
    public String getTags()
    {
        return tags;
    }
    public void setTags(String tags)
    {
        this.tags = tags;
    }
    public Boolean getSubscribed()
    {
        return subscribed;
    }
    public void setSubscribed(Boolean subscribed)
    {
        this.subscribed = subscribed;
    }
    public Boolean getOwned()
    {
        return owned;
    }
    public void setOwned(Boolean owned)
    {
        this.owned = owned;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.id;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.title;
    }

    @Override
    public Instant getDateDeletedOnline()
    {
        return null;
    }
}