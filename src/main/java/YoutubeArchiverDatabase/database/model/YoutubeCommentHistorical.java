package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubecommenthistorical", schema = "youtubearchiver")
public class YoutubeCommentHistorical extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeCommentHistorical()
    {
        this.id = UUID.randomUUID().toString();
        this.commentId = null;
        this.text = null;
        this.dateCreated = Instant.now();
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String id;

    @Column(name = "commentId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String commentId;

    @Column(name = "text", length = 10000)
    @DataColumn(required = false,  calculateHash = true)
    public String text;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public Instant dateCreated;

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