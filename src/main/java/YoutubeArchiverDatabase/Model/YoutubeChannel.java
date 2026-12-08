package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "youtubechannel", schema = "youtubearchiver")
public class YoutubeChannel extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "onlineEntityId", nullable = false)
    private OnlineEntity onlineentity;

    @Column(name = "name", length = 500)
    private String name;

    @Column(name = "imageURL", length = 3000)
    private String imageURL;

    @Column(name = "description", length = 10000)
    private String description;

    @Column(name = "followerCount")
    private Integer followerCount;

    @Column(name = "verified")
    private Boolean verified;

    public YoutubeChannel()
    {
        this.onlineentity = new OnlineEntity();
        this.verified = false;
        this.followerCount = 0;
        this.description = "";
        this.imageURL = "";
        this.name = "";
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

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getImageURL()
    {
        return imageURL;
    }

    public void setImageURL(String imageURL)
    {
        this.imageURL = imageURL;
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
        return this.getName();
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