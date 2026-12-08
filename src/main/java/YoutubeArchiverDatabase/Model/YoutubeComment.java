package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Entity
@Table(name = "youtubecomment", schema = "youtubearchiver")
public class YoutubeComment extends YoutubeArchiverEntityBase
{
    @Id
    @ColumnDefault("''")
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @ColumnDefault("''")
    @JoinColumn(name = "onlineEntityId", nullable = false)
    private OnlineEntity onlineentity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parentId")
    private YoutubeComment parent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userId", nullable = false)
    private YoutubeUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channelId", nullable = false)
    private YoutubeChannel channel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ColumnDefault("''")
    @JoinColumn(name = "videoId", nullable = false)
    private YoutubeVideo video;

    @Column(name = "text", length = 10000)
    private String text;

    public YoutubeComment()
    {
        this.onlineentity = new  OnlineEntity();
        this.video = new  YoutubeVideo();
        this.channel = new  YoutubeChannel();
        this.user = new YoutubeUser();
        this.parent = null;
        this.text = "";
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

    public YoutubeComment getParent()
    {
        return parent;
    }

    public void setParent(YoutubeComment parent)
    {
        this.parent = parent;
    }

    public YoutubeUser getUser()
    {
        return user;
    }

    public void setUser(YoutubeUser user)
    {
        this.user = user;
    }

    public YoutubeChannel getChannel()
    {
        return channel;
    }

    public void setChannel(YoutubeChannel channel)
    {
        this.channel = channel;
    }

    public YoutubeVideo getVideo()
    {
        return video;
    }

    public void setVideo(YoutubeVideo video)
    {
        this.video = video;
    }

    public String getText()
    {
        return text;
    }

    public void setText(String text)
    {
        this.text = text;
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
        return this.getText();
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