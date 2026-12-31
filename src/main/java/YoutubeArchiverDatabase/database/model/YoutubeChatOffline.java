package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubechatoffline", schema = "youtubearchiver")
public class YoutubeChatOffline extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeChatOffline()
    {
        this.chatId = null;
    }
    public YoutubeChatOffline(String chatId)
    {
        this.chatId = chatId;
    }

    @Id
    @Column(name = "chatId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String chatId;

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
        return this.chatId;
    }

    @Override
    public String GetName()
    {
        return this.chatId;
    }

}