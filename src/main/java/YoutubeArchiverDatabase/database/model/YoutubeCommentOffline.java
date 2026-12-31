package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubecommentoffline", schema = "youtubearchiver")
public class YoutubeCommentOffline extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeCommentOffline()
    {
        this.commentId = null;                           // Required!
        this.note = null;
        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
    }
    public YoutubeCommentOffline(String commentId)
    {
        this.commentId = commentId;                      // Required!
        this.note = null;
        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
    }

    @Id
    @Column(name = "commentId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String commentId;

    @Column(name = "note", length = 1000)
    @DataColumn(required = false, calculateHash = true)
    public String note;

    @Column(name = "unread", nullable = false)
    @DataColumn(required = true, calculateHash = false)
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean malicious;

    @Override
    public String GetId()
    {
        return this.commentId;
    }

    @Override
    public String GetName()
    {
        return this.commentId;
    }
}