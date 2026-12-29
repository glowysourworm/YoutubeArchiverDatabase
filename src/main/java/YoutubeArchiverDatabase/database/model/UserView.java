package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.BooleanCssStyle;
import YoutubeArchiverDatabase.database.annotation.DataColumn;
import YoutubeArchiverDatabase.database.annotation.DisplayColumn;
import YoutubeArchiverDatabase.database.annotation.SearchColumn;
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
    @DisplayColumn(displayName = "Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DisplayColumn(displayName = "Name", isDisplayColumn = true, order = 0)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isDefault = true)
    public String name;

    @Column(name = "userIconURL", length = 3000)
    @DisplayColumn(displayName = "User Icon")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String userIconURL;

    @Column(name = "verified", nullable = false)
    @DisplayColumn(displayName = "Verified")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Boolean verified;

    @Column(name = "dateDeletedOnline")
    @DisplayColumn(displayName = "Date Deleted Online")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Instant dateDeletedOnline;

    @Column(name = "unread", nullable = false)
    @DisplayColumn(displayName = "Unread")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "unread")
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DisplayColumn(displayName = "Important", isDisplayColumn = true, order = 1)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "important")
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DisplayColumn(displayName = "Suspicious", isDisplayColumn = true, order = 2)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "suspicious")
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DisplayColumn(displayName = "Malicious", isDisplayColumn = true, order = 3)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "malicious")
    public Boolean malicious;

    @Column(name = "dateCreated", nullable = false)
    @DisplayColumn(displayName = "Date Created")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DisplayColumn(displayName = "Date Modified")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Instant dateModified;

    @Column(name = "dateDeleted")
    @DisplayColumn(displayName = "Date Deleted")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Instant dateDeleted;

    @Column(name = "hashValue", nullable = false, length = 1000)
    @DisplayColumn(displayName = "Hash Value")
    @DataColumn(required = true, calculateHash = false)
    @SearchColumn(isSearchable = false)
    public String hashValue;

    @Column(name = "owned")
    @DisplayColumn(displayName = "Owned", isDisplayColumn = true, order = 4)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "owned")
    public Boolean owned;

    @Column(name = "note", length = 1000)
    @DisplayColumn(displayName = "Note")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public String note;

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