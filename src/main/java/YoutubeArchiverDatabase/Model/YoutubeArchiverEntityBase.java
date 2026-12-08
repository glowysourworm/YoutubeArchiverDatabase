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

    /// Returns the OnlineEntity (Base) associated with this entity hierarchy
    public abstract OnlineEntity GetOnlineEntity();

    /// Returns the TrackedEntity (Base) associated with this entity hierarchy
    public abstract TrackedEntity GetTrackedEntity();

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
    public abstract void setHashValue(String value);

    /// NEEDED FOR PRIMARY KEY COMPARISON!  This is called by hibernate to compare instances!
    /// @param other the reference object with which to compare.
    /// @return True if the entity is considered equal (SHOULD BE PRIMARY KEY ONLY!)
    @Override
    public boolean equals(Object other)
    {
        var entity = (YoutubeArchiverEntityBase) other;

        if (entity == null)
            return false;

        // PRIMARY KEY CONSTRAINT!  These methods are not otherwise used.
        return this.GetId().equals(entity.GetId());
    }

    /// NEEDED FOR PRIMARY KEY COMPARISON!  Hibernate tries to create duplicates if these
    /// indicate a non-equal entity. So, the two constraints are:  PK comparison; and pointer
    /// comparison (java's hash code identity)
    /// @return Java's hash code default
    @Override
    public int hashCode()
    {
        return super.hashCode();
    }
}
