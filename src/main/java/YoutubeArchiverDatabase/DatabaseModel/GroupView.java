package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "groupview", schema = "youtubearchiver")
public class GroupView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(displayName = "Id")
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(displayName = "Name", isDefaultSearch = true, defaultColumn = true, order = 0)
    public String name;

    @Column(name = "type", nullable = false, length = 100)
    @DataColumn(displayName = "Type", defaultColumn = true, order = 1)
    public String type;

    @Column(name = "description", length = 1000)
    @DataColumn(displayName = "Description", defaultColumn = true, order = 2)
    public String description;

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

    @Override
    public Instant getDateCreated()
    {
        return null;
    }

    @Override
    public Instant getDateModified()
    {
        return null;
    }

    @Override
    public Instant getDateDeleted()
    {
        return null;
    }

    @Override
    public Boolean getUnread()
    {
        return null;
    }

    @Override
    public Boolean getImportant()
    {
        return null;
    }

    @Override
    public Boolean getSuspicious()
    {
        return null;
    }

    @Override
    public Boolean getMalicious()
    {
        return null;
    }

    @Override
    public Instant getDateDeletedOnline()
    {
        return null;
    }
}