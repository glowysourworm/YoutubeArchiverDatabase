package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import YoutubeArchiverDatabase.database.annotation.DisplayColumn;
import YoutubeArchiverDatabase.database.annotation.SearchColumn;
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
    @DisplayColumn(displayName = "Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DisplayColumn(displayName = "Name", isDisplayColumn = true, order = 0)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isDefault = true)
    public String name;

    @Column(name = "type", nullable = false, length = 100)
    @DisplayColumn(displayName = "Type", isDisplayColumn = true, order = 1)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String type;

    @Column(name = "description", length = 1000)
    @DisplayColumn(displayName = "Description", isDisplayColumn = true, order = 2)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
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