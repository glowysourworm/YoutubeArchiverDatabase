package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "localcommentview", schema = "youtubearchiver")
public class LocalCommentView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(displayName = "Id")
    public String id;

    @Column(name = "attachedTrackedEntityId", nullable = false, length = 100)
    @DataColumn(displayName = "Attached Id")
    public String attachedTrackedEntityId;

    @Column(name = "important", nullable = false)
    @DataColumn(displayName = "Important", rowStyle = "important")
    public Boolean important;

    @Column(name = "text", length = 10000)
    @DataColumn(displayName = "Text", defaultColumn = true, order = 0, isDefaultSearch = true)
    public String text;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(displayName = "Date Created", defaultColumn = true, order = 1)
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DataColumn(displayName = "Date Modified", defaultColumn = true, order = 2)
    public Instant dateModified;

    @Column(name = "dateDeleted")
    @DataColumn(displayName = "Date Deleted")
    public Instant dateDeleted;

    @Column(name = "apiCreated", nullable = false)
    @DataColumn(displayName = "Google API")
    public Boolean apiCreated;

    @Column(name = "hashValue", nullable = false, length = 1000)
    @DataColumn(displayName = "Hash Value")
    public String hashValue;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.id;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.id;
    }

    @Override
    public Boolean getApiCreated()
    {
        return this.apiCreated;
    }

    @Override
    public Instant getDateCreated()
    {
        return this.dateCreated;
    }

    @Override
    public Instant getDateModified()
    {
        return this.dateModified;
    }

    @Override
    public Instant getDateDeleted()
    {
        return this.dateDeleted;
    }

    @Override
    public Boolean getUnread()
    {
        return null;
    }

    @Override
    public Boolean getImportant()
    {
        return this.important;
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