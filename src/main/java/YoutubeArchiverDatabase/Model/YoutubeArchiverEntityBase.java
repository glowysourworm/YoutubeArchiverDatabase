package YoutubeArchiverDatabase.Model;

import jakarta.persistence.MappedSuperclass;

import java.time.Instant;

@MappedSuperclass
public abstract class YoutubeArchiverEntityBase
{
    public YoutubeArchiverEntityBase()
    {

    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    /// @return Primary key (String)
    public abstract String GetId();

    /// Sets the primary key ID for the hierarchy - which may include several objects!
    /// @param primaryId Primary key for the object hierarchy
    public abstract void SetId(String primaryId);

    /// This will be a display name for any derived entity
    public abstract String GetName();

    /// Returns true if the entity is (not) an OnlineEntity (remote)
    public abstract boolean isLocal();

    public abstract Instant getDateCreated();
    public abstract Instant getDateModified();
    public abstract Instant getDateDeleted();
    public abstract Boolean getApiCreated();
    public abstract String getHashValue();

    public abstract void setDateCreated(Instant value);
    public abstract void setDateModified(Instant value);
    public abstract void setDateDeleted(Instant value);
    public abstract void setApiCreated(Boolean value);
    public abstract void setHashValue(String vlaue);

}
