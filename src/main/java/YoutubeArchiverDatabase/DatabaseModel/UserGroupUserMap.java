package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "usergroupusermap", schema = "youtubearchiver")
public class UserGroupUserMap extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true)
    public String id;

    @Column(name = "userId", nullable = false)
    @DataColumn(required = true)
    public String userId;

    @ColumnDefault("''")
    @Column(name = "userGroupId", nullable = false)
    @DataColumn(required = true)
    public String userGroupId;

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
        return this.id;
    }
}