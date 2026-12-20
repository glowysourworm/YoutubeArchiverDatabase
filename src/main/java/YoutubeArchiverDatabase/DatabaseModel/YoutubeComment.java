package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubecomment", schema = "youtubearchiver")
public class YoutubeComment extends YoutubeArchiverEntityBase
{
    @Id
    @ColumnDefault("''")
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String onlineEntityId;

    @Column(name = "parentId")
    @DataColumn(required = true,  calculateHash = false)
    public String parentId;

    @Column(name = "userId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String userId;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String channelId;

    @ColumnDefault("''")
    @Column(name = "videoId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String videoId;

    @Column(name = "text", length = 10000)
    @DataColumn(required = true,  calculateHash = true)
    public String text;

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
        return this.onlineEntityId;
    }
}