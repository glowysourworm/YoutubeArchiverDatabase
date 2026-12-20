package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubechat", schema = "youtubearchiver")
public class YoutubeChat extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String onlineEntityId;

    @Column(name = "videoId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String videoId;

    @Column(name = "userChannelId", length = 100)
    @DataColumn(required = false,  calculateHash = false)
    public String userChannelId;

    @Column(name = "userSimpleName", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String userSimpleName;

    @Column(name = "userImageUrl", length = 3000)
    @DataColumn(required = false,  calculateHash = false)
    public String userImageUrl;

    @Column(name = "postedTimestamp")
    @DataColumn(required = false,  calculateHash = false)
    public Instant postedTimestamp;

    @Column(name = "videoTimestamp")
    @DataColumn(required = false,  calculateHash = false)
    public Instant videoTimestamp;

    @Column(name = "message", nullable = false, length = 300)
    @DataColumn(required = true,  calculateHash = true)
    public String message;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.onlineEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.onlineEntityId;
    }
}