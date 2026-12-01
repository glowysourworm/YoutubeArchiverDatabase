package YoutubeArchiverDatabase.Model;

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
    public abstract String getId();

    public abstract String GetName();
}
