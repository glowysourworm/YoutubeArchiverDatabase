package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "userview", schema = "youtubearchiver")
public class UserView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(displayName = "Id")
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(displayName = "Name", defaultColumn = true, order = 0, isDefaultSearch = true)
    public String name;

    @Column(name = "userIconURL", length = 3000)
    @DataColumn(displayName = "User Icon")
    public String userIconURL;

    @Column(name = "verified", nullable = false)
    @DataColumn(displayName = "Verified")
    public Boolean verified;

    @Column(name = "dateDeletedOnline")
    @DataColumn(displayName = "Date Deleted Online")
    public Instant dateDeletedOnline;

    @Column(name = "unread", nullable = false)
    @DataColumn(displayName = "Unread", rowStyle = "unread")
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DataColumn(displayName = "Important", rowStyle = "important", defaultColumn = true, order = 1)
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DataColumn(displayName = "Suspicious", rowStyle = "suspicious", defaultColumn = true, order = 2)
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DataColumn(displayName = "Malicious", rowStyle = "malicious", defaultColumn = true, order = 3)
    public Boolean malicious;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(displayName = "Date Created")
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DataColumn(displayName = "Date Modified")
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

    @Column(name = "owned")
    @DataColumn(displayName = "Owned", rowStyle = "owned", defaultColumn = true, order = 4)
    public Boolean owned;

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
        return this.name;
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
        return this.unread;
    }

    @Override
    public Boolean getImportant()
    {
        return this.important;
    }

    @Override
    public Boolean getSuspicious()
    {
        return this.suspicious;
    }

    @Override
    public Boolean getMalicious()
    {
        return this.malicious;
    }

    @Override
    public Instant getDateDeletedOnline()
    {
        return this.dateDeletedOnline;
    }
}