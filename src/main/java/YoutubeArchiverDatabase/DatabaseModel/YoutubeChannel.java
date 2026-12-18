package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "youtubechannel", schema = "youtubearchiver")
public class YoutubeChannel extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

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

    public String getOnlineEntityId()
    {
        return onlineEntityId;
    }

    public void setOnlineEntityId(String onlineEntityId)
    {
        this.onlineEntityId = onlineEntityId;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public Integer getFollowerCount()
    {
        return followerCount;
    }

    public void setFollowerCount(Integer followerCount)
    {
        this.followerCount = followerCount;
    }

    public Boolean getVerified()
    {
        return verified;
    }

    public void setVerified(Boolean verified)
    {
        this.verified = verified;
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
        return this.onlineEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getTitle();
    }
}