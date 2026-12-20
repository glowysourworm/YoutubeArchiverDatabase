package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubeuser", schema = "youtubearchiver")
public class YoutubeUser extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String onlineEntityId;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String name;

    @Column(name = "userIconURL", length = 3000)
    @DataColumn(required = false,  calculateHash = true)
    public String userIconURL;

    @Column(name = "verified", nullable = false)
    @DataColumn(required = false,  calculateHash = true)
    public Boolean verified;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.onlineEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.name;
    }
}