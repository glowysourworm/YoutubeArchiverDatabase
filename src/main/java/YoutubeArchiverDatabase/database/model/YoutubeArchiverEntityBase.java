package YoutubeArchiverDatabase.database.model;

import jakarta.persistence.MappedSuperclass;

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

    /// This will be a display name for any derived entity
    public abstract String GetName();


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
        return this.GetId().hashCode();
    }

    /// Returns the display name GetName()
    @Override
    public String toString()
    {
        return this.GetName();
    }

}
