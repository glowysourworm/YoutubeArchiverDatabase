package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubechannel", schema = "youtubearchiver")
public class YoutubeChannel extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeChannel()
    {
        this.id = UUID.randomUUID().toString();
        this.name = "(Unknown)";
        this.verified = false;
        this.title = "(Unknown)";
        this.followerCount = 0;
        this.subscribed = false;
        this.owned = false;
        this.dateCreated = Instant.now();
        this.dateModified = Instant.now();
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String name;

    @Column(name = "description", length = 10000)
    @DataColumn(required = false,  calculateHash = true)
    public String description;

    @Column(name = "followerCount")
    @DataColumn(required = true,  calculateHash = true)
    public Integer followerCount;

    @Column(name = "verified")
    @DataColumn(required = true,  calculateHash = true)
    public Boolean verified;

    @Column(name = "title", nullable = false, length = 500)
    @DataColumn(required = true,  calculateHash = true)
    public String title;

    @Column(name = "thumbnailURL", length = 3000)
    @DataColumn(required = false,  calculateHash = true)
    public String thumbnailURL;

    @Column(name = "bannerURL", length = 3000)
    @DataColumn(required = false,  calculateHash = true)
    public String bannerURL;

    @Column(name = "owned")
    @DataColumn(required = true,  calculateHash = true)
    public Boolean owned;

    @Column(name = "subscribed")
    @DataColumn(required = true,  calculateHash = true)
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