package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "channel", schema = "youtubearchiver")
public class Channel extends YoutubeArchiverEntityBase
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

    public Channel()
    {

    }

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

    public String getName()
    {
        return name;
    }

    public String getImageURL()
    {
        return imageURL;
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

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getId();
    }

    @Override
    public void SetId(String primaryId)
    {
        this.id = primaryId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getName();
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

    /// Returns true if the entity is (not) an OnlineEntity (remote)
    @Override
    public boolean isLocal()
    {
        return !this.getApiCreated();
    }
}