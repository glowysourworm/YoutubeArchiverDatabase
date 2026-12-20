package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubeuserchannelmap", schema = "youtubearchiver")
public class YoutubeUserChannelMap extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String id;

    @Column(name = "userId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String userId;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String channelId;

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