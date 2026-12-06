package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Immutable
@Table(name = "video", schema = "youtubearchiver")
public class Video extends YoutubeArchiverTrackedEntity
{
    @Id
    @Column(name = "id", nullable = false, updatable = false, length = 100)
    private String id;

    @Column(name = "channelId", nullable = false, length = 100)
    private String channelId;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "imageURL", length = 3000)
    private String imageURL;

    @Column(name = "hashValue", nullable = false, length = 1000)
    private String hashValue;

    @Column(name = "apiCreated", nullable = false)
    private Boolean apiCreated;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted;

    @Column(name = "deletedOnline", nullable = false)
    private Boolean deletedOnline;

    @Column(name = "dateCreated", nullable = false)
    private Instant dateCreated;

    @Column(name = "dateModified")
    private Instant dateModified;

    @Column(name = "dateDeletedOnline")
    private Instant dateDeletedOnline;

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

    @Column(name = "fileName", length = 300)
    private String fileName;

    @Column(name = "description", length = 10000)
    private String description;

    public String getId()
    {
        return id;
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

    public String getHashValue()
    {
        return hashValue;
    }

    public Boolean getApiCreated()
    {
        return apiCreated;
    }

    public Boolean getDeleted()
    {
        return deleted;
    }

    public Boolean getDeletedOnline()
    {
        return deletedOnline;
    }

    public Instant getDateCreated()
    {
        return dateCreated;
    }

    public Instant getDateModified()
    {
        return dateModified;
    }

    public Instant getDateDeletedOnline()
    {
        return dateDeletedOnline;
    }

    public String getVideoId()
    {
        return videoId;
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

    public String getFileName()
    {
        return fileName;
    }

    public String getDescription()
    {
        return description;
    }


    @Override
    public String GetName()
    {
        return this.getTitle();
    }

    /// Returns true if this is offline data entity not associated with any online
    /// web services.
    @Override
    public Boolean isLocal()
    {
        return false;
    }

    @Override
    public void setHashValue(String hashValue)
    {

    }
}