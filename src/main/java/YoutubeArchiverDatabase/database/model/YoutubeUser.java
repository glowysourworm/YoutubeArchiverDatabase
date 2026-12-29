package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubeuser", schema = "youtubearchiver")
public class YoutubeUser extends YoutubeArchiverEntityBase
{
    @JsonCreator
    public YoutubeUser()
    {
        this.id = UUID.randomUUID().toString();
        this.name = "(Unknown)";
        this.owned = false;
        this.verified = false;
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

    @Column(name = "userIconURL", length = 3000)
    @DataColumn(required = false,  calculateHash = true)
    public String userIconURL;

    @Column(name = "verified", nullable = false)
    @DataColumn(required = false,  calculateHash = true)
    public Boolean verified;

    @Column(name = "owned", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public Boolean owned;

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
        return this.name;
    }
}