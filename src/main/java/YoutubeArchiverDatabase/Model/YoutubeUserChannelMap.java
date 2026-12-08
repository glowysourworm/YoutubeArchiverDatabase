package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "youtubeuserchannelmap", schema = "youtubearchiver")
public class YoutubeUserChannelMap extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userId", nullable = false)
    private YoutubeUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channelId", nullable = false)
    private YoutubeChannel channel;

    public YoutubeUserChannelMap()
    {
        this.user = new YoutubeUser();
        this.channel = new YoutubeChannel();
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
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

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getId();
    }

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    ///
    /// @param primaryId Primary key for the object hierarchy
    @Override
    public void SetId(String primaryId)
    {
        this.setId(primaryId);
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
        return null;
    }

    @Override
    public String GetName()
    {
        return this.getId();
    }

    @Override
    public boolean isLocal()
    {
        return true;
    }

    @Override
    public Instant getDateCreated()
    {
        return null;
    }

    @Override
    public Instant getDateModified()
    {
        return null;
    }

    @Override
    public Instant getDateDeleted()
    {
        return null;
    }

    @Override
    public Boolean getApiCreated()
    {
        return null;
    }

    @Override
    public String getHashValue()
    {
        return "";
    }
    @Override
    public void setDateCreated(Instant value)
    {
    }

    @Override
    public void setDateModified(Instant value)
    {
    }

    @Override
    public void setDateDeleted(Instant value)
    {
    }

    @Override
    public void setApiCreated(Boolean value)
    {
    }

    @Override
    public void setHashValue(String value)
    {
    }
}