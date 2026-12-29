package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.BooleanCssStyle;
import YoutubeArchiverDatabase.database.annotation.DataColumn;
import YoutubeArchiverDatabase.database.annotation.DisplayColumn;
import YoutubeArchiverDatabase.database.annotation.SearchColumn;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "videoview", schema = "youtubearchiver")
public class VideoView extends YoutubeArchiverViewBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DisplayColumn(displayName = "Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String id;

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

    @Column(name = "channelId", nullable = false, length = 100)
    @DisplayColumn(displayName = "Channel Id")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    public String channelId;

    @Column(name = "title", length = 100)
    @DisplayColumn(displayName = "Title", isDisplayColumn = true, order = 0)
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public String title;

    @Column(name = "imageURL", length = 3000)
    @DisplayColumn(displayName = "Image")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String imageURL;

    @Column(name = "duration")
    @DisplayColumn(displayName = "Duration")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public LocalTime duration;

    @Column(name = "viewCount")
    @DisplayColumn(displayName = "Views", isDisplayColumn = true, order = 1)
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Integer viewCount;

    @Column(name = "likeCount")
    @DisplayColumn(displayName = "Likes", isDisplayColumn = true, order = 2)
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Integer likeCount;

    @Column(name = "commentCount")
    @DisplayColumn(displayName = "Comments", isDisplayColumn = true, order = 3)
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Integer commentCount;

    @Column(name = "isLive")
    @DisplayColumn(displayName = "Is Live")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Boolean isLive;

    @Column(name = "wasLive")
    @DisplayColumn(displayName = "Was Live")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Boolean wasLive;

    @Column(name = "isDownloaded")
    @DisplayColumn(displayName = "Downloaded")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Boolean isDownloaded;

    @Column(name = "isAudioOnlyDownload")
    @DisplayColumn(displayName = "Audio Only")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Boolean isAudioOnlyDownload;

    @Column(name = "formatExtension", length = 30)
    @DisplayColumn(displayName = "Format")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String formatExtension;

    @Column(name = "fullTitle", length = 300)
    @DisplayColumn(displayName = "Full Title")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public String fullTitle;

    @Column(name = "categories", length = 300)
    @DisplayColumn(displayName = "Categories")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public String categories;

    @Column(name = "descriptionFileName", length = 300)
    @DisplayColumn(displayName = "Description File")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String descriptionFileName;

    @Column(name = "formatId", length = 20)
    @DisplayColumn(displayName = "Format Id")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String formatId;

    @Column(name = "formatName", length = 100)
    @DisplayColumn(displayName = "Format")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String formatName;

    @Column(name = "formatsFileName", length = 300)
    @DisplayColumn(displayName = "Format Info File")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String formatsFileName;

    @Column(name = "liveStatus", length = 50)
    @DisplayColumn(displayName = "Live Status")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public String liveStatus;

    @Column(name = "mediaFileName", length = 300)
    @DisplayColumn(displayName = "Media File")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String mediaFileName;

    @Column(name = "subtitlesFileName", length = 300)
    @DisplayColumn(displayName = "Subtitle Info File")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn(isSearchable = false)
    public String subtitlesFileName;

    @Column(name = "tags", length = 300)
    @DisplayColumn(displayName = "Tags")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public String tags;

    @Column(name = "owned")
    @DisplayColumn(displayName = "Owned")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "owned")
    public Boolean owned;

    @Column(name = "subscribed", nullable = false)
    @DisplayColumn(displayName = "Subscribed")
    @DataColumn(required = true, calculateHash = true)
    @SearchColumn
    @BooleanCssStyle(rowStyle = "subscribed")
    public Boolean subscribed;

    @Column(name = "dateDeletedOnline")
    @DisplayColumn(displayName = "Date Deleted Online")
    @DataColumn(required = false, calculateHash = true)
    @SearchColumn
    public Instant dateDeletedOnline;

    @Column(name = "note", length = 1000)
    @DisplayColumn(displayName = "Note")
    @DataColumn(required = false, calculateHash = true)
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
        return this.title;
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