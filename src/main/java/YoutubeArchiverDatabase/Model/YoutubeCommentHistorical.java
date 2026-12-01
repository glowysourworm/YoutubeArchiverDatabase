package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "youtubecommenthistorical", schema = "youtubearchiver")
public class YoutubeCommentHistorical extends YoutubeArchiverHashedEntity
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "commentId", nullable = false, length = 100)
    private String commentId;

    @Column(name = "dateCreated", nullable = false)
    private Instant dateCreated;

    @Column(name = "apiCreated", nullable = false)
    private Boolean apiCreated;

    @Column(name = "hashValue", nullable = false, length = 1000)
    private String hashValue;

    @Column(name = "text", length = 10000)
    private String text;

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCommentId() {
        return commentId;
    }

    public void setCommentId(String commentId) {
        this.commentId = commentId;
    }

    public Instant getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Instant dateCreated) {
        this.dateCreated = dateCreated;
    }

    public Boolean getApiCreated() {
        return apiCreated;
    }

    public void setApiCreated(Boolean apiCreated) {
        this.apiCreated = apiCreated;
    }

    @Override
    public String getHashValue() {
        return hashValue;
    }

    @Override
    public void setHashValue(String hashValue) {
        this.hashValue = hashValue;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public String GetName()
    {
        return this.getId();
    }
}