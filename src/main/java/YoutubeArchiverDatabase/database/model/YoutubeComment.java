package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubecomment", schema = "youtubearchiver")
public class YoutubeComment extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeComment()
    {
        this.id = UUID.randomUUID().toString();
        this.parentId = null;
        this.userId = null;
        this.channelId = null;
        this.videoId = null;
        this.isFavorited = false;
        this.isPinned = false;
        this.likeCount = 0;
        this.text = "";
        this.dateCreated = Instant.now();
        this.dateModified = Instant.now();
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    public String id;

    @Column(name = "parentId")
    @DataColumn(required = false,  calculateHash = true)
    public String parentId;

    @Column(name = "userId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String userId;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String channelId;

    @ColumnDefault("''")
    @Column(name = "videoId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String videoId;

    @Column(name = "isFavorited", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public Boolean isFavorited;

    @Column(name = "isPinned", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public Boolean isPinned;

    @Column(name = "likeCount", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public Integer likeCount;

    @Column(name = "text", length = 10000)
    @DataColumn(required = false,  calculateHash = true)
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