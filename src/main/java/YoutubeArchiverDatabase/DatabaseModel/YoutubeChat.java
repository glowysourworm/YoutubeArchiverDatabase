package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubechat", schema = "youtubearchiver")
public class YoutubeChat extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String id;

    @Column(name = "videoId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String videoId;

    @Column(name = "userChannelId", length = 100)
    @DataColumn(required = false,  calculateHash = true)
    public String userChannelId;

    @Column(name = "userSimpleName", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String userSimpleName;

    @Column(name = "userImageUrl", length = 3000)
    @DataColumn(required = false,  calculateHash = true)
    public String userImageUrl;

    @Column(name = "postedTimestamp")
    @DataColumn(required = false,  calculateHash = true)
    public Instant postedTimestamp;

    @Column(name = "videoTimestamp")
    @DataColumn(required = false,  calculateHash = true)
    public Instant videoTimestamp;

    @Column(name = "message", nullable = false, length = 300)
    @DataColumn(required = true,  calculateHash = true)
    public String message;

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