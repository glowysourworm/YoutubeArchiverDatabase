package YoutubeArchiverDatabase.DatabaseModel;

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
    @DataColumn(displayName = "Id")
    public String id;

    @Column(name = "unread", nullable = false)
    @DataColumn(displayName = "Unread", rowStyle = "unread")
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DataColumn(displayName = "Important", rowStyle = "important")
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DataColumn(displayName = "Suspicious", rowStyle = "suspicious")
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DataColumn(displayName = "Malicious", rowStyle = "malicious")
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

    @Column(name = "channelId", nullable = false, length = 100)
    @DataColumn(displayName = "Channel Id")
    public String channelId;

    @Column(name = "title", length = 100)
    @DataColumn(displayName = "Title", defaultColumn = true, order = 0, isDefaultSearch = true)
    public String title;

    @Column(name = "imageURL", length = 3000)
    @DataColumn(displayName = "Image")
    public String imageURL;

    @Column(name = "duration")
    @DataColumn(displayName = "Duration")
    public LocalTime duration;

    @Column(name = "viewCount")
    @DataColumn(displayName = "Views", defaultColumn = true, order = 1)
    public Integer viewCount;

    @Column(name = "likeCount")
    @DataColumn(displayName = "Likes", defaultColumn = true, order = 2)
    public Integer likeCount;

    @Column(name = "commentCount")
    @DataColumn(displayName = "Comments", defaultColumn = true, order = 3)
    public Integer commentCount;

    @Column(name = "isLive")
    @DataColumn(displayName = "Is Live")
    public Boolean isLive;

    @Column(name = "wasLive")
    @DataColumn(displayName = "Was Live")
    public Boolean wasLive;

    @Column(name = "isDownloaded")
    @DataColumn(displayName = "Downloaded")
    public Boolean isDownloaded;

    @Column(name = "isAudioOnlyDownload")
    @DataColumn(displayName = "Audio Only")
    public Boolean isAudioOnlyDownload;

    @Column(name = "formatExtension", length = 30)
    @DataColumn(displayName = "Format")
    public String formatExtension;

    @Column(name = "fullTitle", length = 300)
    @DataColumn(displayName = "Full Title")
    public String fullTitle;

    @Column(name = "categories", length = 300)
    @DataColumn(displayName = "Categories")
    public String categories;

    @Column(name = "descriptionFileName", length = 300)
    @DataColumn(displayName = "Description File")
    public String descriptionFileName;

    @Column(name = "formatId", length = 20)
    @DataColumn(displayName = "Format Id")
    public String formatId;

    @Column(name = "formatName", length = 100)
    @DataColumn(displayName = "Format")
    public String formatName;

    @Column(name = "formatsFileName", length = 300)
    @DataColumn(displayName = "Format Info File")
    public String formatsFileName;

    @Column(name = "liveStatus", length = 50)
    @DataColumn(displayName = "Live Status")
    public String liveStatus;

    @Column(name = "mediaFileName", length = 300)
    @DataColumn(displayName = "Media File", defaultColumn = true, order = 4)
    public String mediaFileName;

    @Column(name = "subtitlesFileName", length = 300)
    @DataColumn(displayName = "Subtitle Info File")
    public String subtitlesFileName;

    @Column(name = "tags", length = 300)
    @DataColumn(displayName = "Tags")
    public String tags;

    @Column(name = "subscribed")
    @DataColumn(displayName = "Subscribed", rowStyle = "subscribed")
    public Boolean subscribed;

    @Column(name = "owned")
    @DataColumn(displayName = "Owned", rowStyle = "owned")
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
        return this.title;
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
        return null;
    }
}