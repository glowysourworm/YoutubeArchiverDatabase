package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "servicerunnertype", schema = "youtubearchiver")
public class ServiceRunnerType extends YoutubeArchiverEntityBase
{
    @Id
    @ColumnDefault("''")
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @ColumnDefault("''")
    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String name;

    @ColumnDefault("''")
    @Column(name = "description", nullable = false, length = 3000)
    @DataColumn(required = true, calculateHash = true)
    public String description;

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