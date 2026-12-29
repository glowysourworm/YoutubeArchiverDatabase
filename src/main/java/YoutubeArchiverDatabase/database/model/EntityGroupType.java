package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Access(AccessType.FIELD)
@Table(name = "entitygrouptype", schema = "youtubearchiver")
public class EntityGroupType extends YoutubeArchiverEntityBase
{
    public EntityGroupType()
    {
        this.id = UUID.randomUUID().toString();
        this.name = null;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String name;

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