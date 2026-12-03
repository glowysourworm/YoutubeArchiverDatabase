package YoutubeArchiverDatabase.Model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "usergroup", schema = "youtubearchiver")
public class UserGroup extends YoutubeArchiverTrackedEntity
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "dateCreated", nullable = false)
    private Instant dateCreated;

    @Column(name = "dateModified")
    private Instant dateModified;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Instant dateCreated) {
        this.dateCreated = dateCreated;
    }

    public Instant getDateModified() {
        return dateModified;
    }

    public void setDateModified(Instant dateModified) {
        this.dateModified = dateModified;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String GetName()
    {
        return this.getName();
    }

    public Boolean isLocal()
    {
        return true;
    }

    // Unused Override
    public Boolean getDeletedOnline()
    {
        return false;
    }

    // Unused Override
    public Boolean getApiCreated()
    {
        return false;
    }

    // Unused Override
    public String getHashValue()
    {
        return "";
    }

    // Unused Override
    public void setHashValue(String value)
    {

    }
}