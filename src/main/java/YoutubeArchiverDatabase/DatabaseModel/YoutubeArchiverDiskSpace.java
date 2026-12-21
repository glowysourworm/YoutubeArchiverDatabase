package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "youtubearchiverdiskspace", schema = "youtubearchiver")
public class YoutubeArchiverDiskSpace extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "`Table`", nullable = false, length = 64)
    public String table;

    @Column(name = "TotalMB")
    public Double totalMB;

    public YoutubeArchiverDiskSpace()
    {
        this.table = null;
        this.totalMB = 0.0;
    }

    public YoutubeArchiverDiskSpace(String table, Double totalMB)
    {
        this.table = table;
        this.totalMB = totalMB;
    }

    @Override
    public Boolean getApiCreated()
    {
        return null;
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

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.table;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.table;
    }
}