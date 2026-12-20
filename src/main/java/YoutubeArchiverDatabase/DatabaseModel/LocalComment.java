package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "localcomment", schema = "youtubearchiver")
public class LocalComment extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String trackedEntityId;

    @ColumnDefault("''")
    @Column(name = "attachedTrackedEntityId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String attachedTrackedEntityId;

    @Column(name = "important", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public Boolean important;

    @Column(name = "text", length = 10000)
    @DataColumn(required = false,  calculateHash = true)
    public String text;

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
        return "";
    }
}