package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubechanneloffline", schema = "youtubearchiver")
public class YoutubeChannelOffline extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeChannelOffline()
    {
        this.id = UUID.randomUUID().toString();
        this.channelId = null;
        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
    }

    public YoutubeChannelOffline(String channelId)
    {
        this.id = UUID.randomUUID().toString();
        this.channelId = channelId;
        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String channelId;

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