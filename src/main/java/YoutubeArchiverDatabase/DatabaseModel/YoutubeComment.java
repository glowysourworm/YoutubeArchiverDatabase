package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubecomment", schema = "youtubearchiver")
public class YoutubeComment extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    public String id;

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

    @Column(name = "hashValue", nullable = false, length = 50)
    @DataColumn(required = true, calculateHash = false)
    public String hashValue;

    @Column(name = "dateDeleted")
    @DataColumn(required = false, calculateHash = true)
    public Instant dateDeleted;

    @Column(name = "dateModified", nullable = false)
    @DataColumn(required = true, calculateHash = false)
    public Instant dateModified;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(required = true, calculateHash = false)
    public Instant dateCreated;

    @Column(name = "dateDeletedOnline")
    @DataColumn(required = false, calculateHash = true)
    public Instant dateDeletedOnline;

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