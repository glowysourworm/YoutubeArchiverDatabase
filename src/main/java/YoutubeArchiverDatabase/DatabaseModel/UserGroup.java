package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usergroup", schema = "youtubearchiver")
public class UserGroup extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getTrackedEntityId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getName();
    }
}