package YoutubeArchiverDatabase.DatabaseModel;

import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import com.google.api.client.util.DateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "channelview", schema = "youtubearchiver")
public class ChannelView extends YoutubeArchiverViewBase
{
    public ChannelView()
    {

    }
    public ChannelView(String id, String title, String description, String thumbnailURL, String bannerURL, Boolean subscribed, Boolean verified, DateTime dateCreated, int followerCount)
    {
        this.id = id;
        this.title = title;
        this.description = description;
        this.thumbnailURL = thumbnailURL;
        this.bannerURL = bannerURL;
        this.subscribed = subscribed;
        this.verified = verified;
        this.dateCreated = DateTimeHelpers.ToInstant(dateCreated);
        this.followerCount = followerCount;
    }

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

    @Column(name = "dateDeletedOnline")
    private Instant dateDeletedOnline;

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

    @Column(name = "description", length = 10000)
    private String description;

    @Column(name = "followerCount")
    private Integer followerCount;

    @Column(name = "verified")
    private Boolean verified;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "thumbnailURL", length = 3000)
    private String thumbnailURL;

    @Column(name = "bannerURL", length = 3000)
    private String bannerURL;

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

    public Instant getDateDeletedOnline()
    {
        return dateDeletedOnline;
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

    public String getDescription()
    {
        return description;
    }

    public Integer getFollowerCount()
    {
        return followerCount;
    }

    public Boolean getVerified()
    {
        return verified;
    }
    public String getTitle()
    {
        return title;
    }
    public void setTitle(String title)
    {
        this.title = title;
    }
    public String getThumbnailURL()
    {
        return thumbnailURL;
    }
    public void setThumbnailURL(String thumbnailURL)
    {
        this.thumbnailURL = thumbnailURL;
    }
    public String getBannerURL()
    {
        return bannerURL;
    }
    public void setBannerURL(String bannerURL)
    {
        this.bannerURL = bannerURL;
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
        return this.getId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getTitle();
    }
}