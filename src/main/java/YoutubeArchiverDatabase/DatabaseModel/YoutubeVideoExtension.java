package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubevideoextension", schema = "youtubearchiver")
public class YoutubeVideoExtension extends YoutubeArchiverEntityBase
{
    public YoutubeVideoExtension()
    {

    }

    @Id
    @Column(name = "videoId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String videoId;

    @Column(name = "duration")
    @DataColumn(required = false,  calculateHash = true)
    public LocalTime duration;

    @Column(name = "viewCount")
    @DataColumn(required = false,  calculateHash = true)
    public Integer viewCount;

    @Column(name = "likeCount")
    @DataColumn(required = false,  calculateHash = true)
    public Integer likeCount;

    @Column(name = "commentCount")
    @DataColumn(required = false,  calculateHash = true)
    public Integer commentCount;

    @Column(name = "isLive")
    @DataColumn(required = false,  calculateHash = true)
    public Boolean isLive;

    @Column(name = "wasLive")
    @DataColumn(required = false,  calculateHash = true)
    public Boolean wasLive;

    @Column(name = "isDownloaded")
    @DataColumn(required = false,  calculateHash = true)
    public Boolean isDownloaded;

    @Column(name = "isAudioOnlyDownload")
    @DataColumn(required = false,  calculateHash = true)
    public Boolean isAudioOnlyDownload;

    @Column(name = "formatExtension", length = 30)
    @DataColumn(required = false,  calculateHash = true)
    public String formatExtension;

    @Column(name = "fullTitle", length = 300)
    @DataColumn(required = false,  calculateHash = true)
    public String fullTitle;

    @Column(name = "categories", length = 1000)
    @DataColumn(required = false,  calculateHash = true)
    public String categories;

    @Column(name = "tags", length = 1000)
    @DataColumn(required = false,  calculateHash = true)
    public String tags;

    @Column(name = "liveStatus", length = 50)
    @DataColumn(required = false,  calculateHash = true)
    public String liveStatus;

    @Column(name = "formatId", length = 20)
    @DataColumn(required = false,  calculateHash = true)
    public String formatId;

    @Column(name = "formatName", length = 100)
    @DataColumn(required = false,  calculateHash = true)
    public String formatName;

    @Column(name = "mediaFileName", length = 300)
    @DataColumn(required = false,  calculateHash = true)
    public String mediaFileName;

    @Column(name = "descriptionFileName", length = 300)
    @DataColumn(required = false,  calculateHash = true)
    public String descriptionFileName;

    @Column(name = "formatsFileName", length = 300)
    @DataColumn(required = false,  calculateHash = true)
    public String formatsFileName;

    @Column(name = "subtitlesFileName", length = 300)
    @DataColumn(required = false,  calculateHash = true)
    public String subtitlesFileName;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.videoId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.fullTitle;
    }
}