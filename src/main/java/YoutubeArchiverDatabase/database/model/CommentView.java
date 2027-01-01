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
@Table(name = "commentview", schema = "youtubearchiver")
public class CommentView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DisplayColumn(displayName = "Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String id;

    @Column(name = "parentId", length = 100)
    @DisplayColumn(displayName = "Parent Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String parentId;

    @Column(name = "userId", nullable = false, length = 100)
    @DisplayColumn(displayName = "User Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String userId;

    @Column(name = "channelId", nullable = false, length = 100)
    @DisplayColumn(displayName = "Channel Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String channelId;

    @Column(name = "videoId", nullable = false, length = 100)
    @DisplayColumn(displayName = "Video Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String videoId;

    @Column(name = "userName", nullable = false, length = 100)
    @DisplayColumn(displayName = "User Name", isDisplayColumn = true)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String userName;

    @Column(name = "userIconURL", nullable = false, length = 3000)
    @DisplayColumn(displayName = "User Icon URL")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String userIconURL;

    @Column(name = "isFavorited", nullable = false)
    @DisplayColumn(displayName = "Favorite")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Boolean isFavorited;

    @Column(name = "isPinned", nullable = false, length = 100)
    @DisplayColumn(displayName = "Pinned")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Boolean isPinned;

    @Column(name = "likeCount", nullable = false, length = 100)
    @DisplayColumn(displayName = "Likes")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Integer likeCount;

    @Column(name = "text", length = 10000)
    @DisplayColumn(displayName = "Text", order = 0)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn(isDefault = true)
    public String text;

    @Column(name = "unread", nullable = false)
    @DisplayColumn(displayName = "Unread")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "unread")
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DisplayColumn(displayName = "Important")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "important")
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DisplayColumn(displayName = "Suspicious")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "suspicious")
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DisplayColumn(displayName = "Malicious")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "malicious")
    public Boolean malicious;

    @Column(name = "dateDeletedOnline")
    @DisplayColumn(displayName = "Date Deleted Online", isDisplayColumn = true, order = 4)
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public Instant dateDeletedOnline;

    @Column(name = "dateCreated", nullable = false)
    @DisplayColumn(displayName = "Date Created", isDisplayColumn = true, order = 2)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DisplayColumn(displayName = "Date Modified", isDisplayColumn = true,  order = 3)
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public Instant dateModified;

    @Column(name = "dateDeleted")
    @DisplayColumn(displayName = "Date Deleted")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Instant dateDeleted;

    @Column(name = "hashValue", nullable = false, length = 1000)
    @DataColumn(required = true, calculateHash = false)
    @DisplayColumn(displayName = "Hash Value")
    @SearchColumn(isSearchable = false)
    public String hashValue;

    @Column(name = "note", length = 1000)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Note")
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
        return this.id;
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