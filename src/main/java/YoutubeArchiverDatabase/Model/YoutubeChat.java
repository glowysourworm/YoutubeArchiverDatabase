package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "youtubechat", schema = "youtubearchiver")
public class YoutubeChat extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "onlineEntityId", nullable = false)
    private OnlineEntity onlineentity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "videoId", nullable = false)
    private YoutubeVideo video;

    @Column(name = "userChannelId", length = 100)
    private String userChannelId;

    @Column(name = "userSimpleName", nullable = false, length = 100)
    private String userSimpleName;

    @Column(name = "userImageUrl", length = 3000)
    private String userImageUrl;

    @Column(name = "postedTimestamp")
    private Instant postedTimestamp;

    @Column(name = "videoTimestamp")
    private Instant videoTimestamp;

    @Column(name = "message", nullable = false, length = 300)
    private String message;

    public YoutubeChat()
    {
        this.onlineentity = new OnlineEntity();
        this.video = new YoutubeVideo();
        this.userChannelId = "";
        this.userSimpleName = "";
        this.userImageUrl = "";
        this.postedTimestamp = Instant.now();
        this.videoTimestamp = Instant.now();
        this.message = "";
    }

    public String getOnlineEntityId()
    {
        return onlineEntityId;
    }

    public void setOnlineEntityId(String onlineEntityId)
    {
        this.onlineEntityId = onlineEntityId;
    }

    public OnlineEntity getOnlineentity()
    {
        return onlineentity;
    }

    public void setOnlineentity(OnlineEntity onlineentity)
    {
        this.onlineentity = onlineentity;
    }

    public YoutubeVideo getVideo()
    {
        return video;
    }

    public void setVideo(YoutubeVideo video)
    {
        this.video = video;
    }

    public String getUserChannelId()
    {
        return userChannelId;
    }

    public void setUserChannelId(String userChannelId)
    {
        this.userChannelId = userChannelId;
    }

    public String getUserSimpleName()
    {
        return userSimpleName;
    }

    public void setUserSimpleName(String userSimpleName)
    {
        this.userSimpleName = userSimpleName;
    }

    public String getUserImageUrl()
    {
        return userImageUrl;
    }

    public void setUserImageUrl(String userImageUrl)
    {
        this.userImageUrl = userImageUrl;
    }

    public Instant getPostedTimestamp()
    {
        return postedTimestamp;
    }

    public void setPostedTimestamp(Instant postedTimestamp)
    {
        this.postedTimestamp = postedTimestamp;
    }

    public Instant getVideoTimestamp()
    {
        return videoTimestamp;
    }

    public void setVideoTimestamp(Instant videoTimestamp)
    {
        this.videoTimestamp = videoTimestamp;
    }

    public String getMessage()
    {
        return message;
    }

    public void setMessage(String message)
    {
        this.message = message;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getOnlineEntityId();
    }

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.onlineEntityId = primaryId;
        this.onlineentity.SetId(primaryId);
    }

    /// Returns the OnlineEntity (Base) associated with this entity hierarchy
    @Override
    public OnlineEntity GetOnlineEntity()
    {
        return this.onlineentity;
    }

    /// Returns the TrackedEntity (Base) associated with this entity hierarchy
    @Override
    public TrackedEntity GetTrackedEntity()
    {
        return this.onlineentity.GetTrackedEntity();
    }

    @Override
    public String GetName()
    {
        return this.getMessage();
    }
    @Override
    public boolean isLocal()
    {
        return !this.onlineentity.getApiCreated();
    }

    @Override
    public Instant getDateCreated()
    {
        return this.onlineentity.getDateCreated();
    }

    @Override
    public Instant getDateModified()
    {
        return this.onlineentity.getDateModified();
    }

    @Override
    public Instant getDateDeleted()
    {
        return this.onlineentity.getDateDeleted();
    }

    @Override
    public Boolean getApiCreated()
    {
        return this.onlineentity.getApiCreated();
    }

    @Override
    public String getHashValue()
    {
        return this.onlineentity.getHashValue();
    }

    @Override
    public void setDateCreated(Instant value)
    {
        this.onlineentity.setDateCreated(value);
    }

    @Override
    public void setDateModified(Instant value)
    {
        this.onlineentity.setDateModified(value);
    }

    @Override
    public void setDateDeleted(Instant value)
    {
        this.onlineentity.setDateDeleted(value);
    }

    @Override
    public void setApiCreated(Boolean value)
    {
        this.onlineentity.setApiCreated(value);
    }

    @Override
    public void setHashValue(String value)
    {
        this.onlineentity.setHashValue(value);
    }
}