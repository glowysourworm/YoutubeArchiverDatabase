package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "entitygroup", schema = "youtubearchiver")
public class EntityGroup extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String id;

    @Column(name = "typeId", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String typeId;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    public String name;

    @Column(name = "description", length = 1000)
    @DataColumn(required = false, calculateHash = true)
    public String description;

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