package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "entitygroup", schema = "youtubearchiver")
public class EntityGroup extends YoutubeArchiverEntityBase
{
    public EntityGroup()
    {
        this.id = UUID.randomUUID().toString();
        this.parentId = null;
        this.typeId = null;
        this.name = "(Unknown)";
        this.description = null;
        this.searchJson = "{}";
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "parentId", nullable = true, length = 100)
    @DataColumn(required = false, calculateHash = true)
    public String parentId;

    @Column(name = "typeId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String typeId;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String name;

    @Column(name = "description", length = 1000)
    @DataColumn(required = false, calculateHash = true)
    public String description;

    @Lob
    @Column(name = "searchJson", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String searchJson;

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