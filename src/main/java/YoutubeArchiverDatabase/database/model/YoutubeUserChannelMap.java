package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubeuserchannelmap", schema = "youtubearchiver")
public class YoutubeUserChannelMap extends YoutubeArchiverEntityBase
{
    public YoutubeUserChannelMap()
    {
        this.id = UUID.randomUUID().toString();
        this.userId = null;
        this.channelId = null;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String id;

    @Column(name = "userId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String userId;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String channelId;

    @Override
    public String GetId()
    {
        return this.id;
    }

    @Override
    public String GetName()
    {
        return this.id;
    }

}