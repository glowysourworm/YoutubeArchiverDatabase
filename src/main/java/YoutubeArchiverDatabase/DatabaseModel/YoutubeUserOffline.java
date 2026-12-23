package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubeuseroffline", schema = "youtubearchiver")
public class YoutubeUserOffline extends YoutubeArchiverEntityBase
{
    public YoutubeUserOffline()
    {
        this.id = UUID.randomUUID().toString();
    }
    public YoutubeUserOffline(String userId)
    {
        this.id = UUID.randomUUID().toString();
        this.userId = userId;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String id;

    @Column(name = "userId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String userId;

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
        return this.id;
    }

    @Override
    public String GetName()
    {
        return this.id;
    }
}