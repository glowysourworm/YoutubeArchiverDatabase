package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubevideo", schema = "youtubearchiver")
public class YoutubeVideo extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeVideo()
    {
        this.id = UUID.randomUUID().toString();
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String id;

    @Column(name = "channelId", nullable = false)
    @DataColumn(required = true,  calculateHash = true)
    public String channelId;

    @Column(name = "title", length = 100)
    @DataColumn(required = false,  calculateHash = true)
    public String title;

    @Column(name = "imageURL", length = 3000)
    @DataColumn(required = false,  calculateHash = true)
    public String imageURL;

    @Column(name = "owned", nullable = false)
    @DataColumn(required = false,  calculateHash = true)
    public Boolean owned;

    @Column(name = "subscribed", nullable = false)
    @DataColumn(required = false,  calculateHash = true)
    public Boolean subscribed;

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
        return this.title;
    }
}