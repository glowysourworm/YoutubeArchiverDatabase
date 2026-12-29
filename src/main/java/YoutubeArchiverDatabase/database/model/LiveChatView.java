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
@Table(name = "livechatview", schema = "youtubearchiver")
public class LiveChatView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Id")
    @SearchColumn
    public String id;

    @Column(name = "videoId", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Video Id")
    @SearchColumn
    public String videoId;

    @Column(name = "userChannelId", length = 100)
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "User Channel Id")
    @SearchColumn
    public String userChannelId;

    @Column(name = "userSimpleName", nullable = false, length = 100)
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "User Simple Name", isDisplayColumn = true, order = 0)
    @SearchColumn
    public String userSimpleName;

    @Column(name = "userImageUrl", length = 3000)
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "User Image")
    @SearchColumn(isSearchable = false)
    public String userImageUrl;

    @Column(name = "postedTimestamp")
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "Posted At", isDisplayColumn = true, order = 2)
    @SearchColumn
    public Instant postedTimestamp;

    @Column(name = "videoTimestamp")
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "Video Posted At", isDisplayColumn = true, order = 3)
    @SearchColumn
    public Instant videoTimestamp;

    @Column(name = "message", nullable = false, length = 300)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Message", isDisplayColumn = true, order = 1)
    @SearchColumn(isDefault = true)
    public String message;

    @Column(name = "dateDeletedOnline")
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "Date Deleted Online")
    @SearchColumn
    public Instant dateDeletedOnline;

    @Column(name = "unread", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Unread")
    @SearchColumn
    @BooleanCssStyle(rowStyle = "unread")
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Important")
    @SearchColumn
    @BooleanCssStyle(rowStyle = "important")
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Suspicious")
    @SearchColumn
    @BooleanCssStyle(rowStyle = "suspicious")
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Malicious")
    @SearchColumn
    @BooleanCssStyle(rowStyle = "malicious")
    public Boolean malicious;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Date Created")
    @SearchColumn
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    @DisplayColumn(displayName = "Date Modified")
    @SearchColumn
    public Instant dateModified;

    @Column(name = "dateDeleted")
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "Date Deleted")
    @SearchColumn
    public Instant dateDeleted;

    @Column(name = "hashValue", nullable = false, length = 1000)
    @DataColumn(required = true, calculateHash = false)
    @DisplayColumn(displayName = "Hash Value")
    @SearchColumn(isSearchable = false)
    public String hashValue;

    @Column(name = "note", length = 1000)
    @DataColumn(required = false, calculateHash = true)
    @DisplayColumn(displayName = "Note")
    @SearchColumn
    public String note;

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