package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "usergroup", schema = "youtubearchiver")
public class UserGroup extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    @DataColumn(required = true)
    public String trackedEntityId;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String name;

    @Column(name = "description", length = 1000)
    @DataColumn(required = true,  calculateHash = true)
    public String description;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.trackedEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.name;
    }
}