package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "servicerunnertype", schema = "youtubearchiver")
public class ServiceRunnerType extends YoutubeArchiverEntityBase
{
    @Id
    @ColumnDefault("''")
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @ColumnDefault("''")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ColumnDefault("''")
    @Column(name = "description", nullable = false, length = 3000)
    private String description;

    public String getId()
    {
        return id;
    }
    public void setId(String id)
    {
        this.id = id;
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
        return this.id;
    }
    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.name;
    }
}