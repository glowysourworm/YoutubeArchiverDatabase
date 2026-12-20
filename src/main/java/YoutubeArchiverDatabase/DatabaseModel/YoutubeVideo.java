package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubevideo", schema = "youtubearchiver")
public class YoutubeVideo extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String onlineEntityId;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String channelId;

    @Column(name = "title", length = 100)
    @DataColumn(required = false,  calculateHash = false)
    public String title;

    @Column(name = "imageURL", length = 3000)
    @DataColumn(required = false,  calculateHash = false)
    public String imageURL;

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
        return this.title;
    }
}