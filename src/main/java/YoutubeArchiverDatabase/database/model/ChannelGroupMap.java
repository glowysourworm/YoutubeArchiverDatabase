package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "channelgroupmap", schema = "youtubearchiver")
public class ChannelGroupMap extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String channelId;

    @ColumnDefault("''")
    @Column(name = "groupId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String groupId;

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