package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "youtubechat", schema = "youtubearchiver")
public class YoutubeChat extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @Column(name = "videoId", nullable = false)
    private String videoId;

    @Column(name = "userChannelId", length = 100)
    private String userChannelId;

    @Column(name = "userSimpleName", nullable = false, length = 100)
    private String userSimpleName;

    @Column(name = "userImageUrl", length = 3000)
    private String userImageUrl;

    @Column(name = "postedTimestamp")
    private Instant postedTimestamp;

    @Column(name = "videoTimestamp")
    private Instant videoTimestamp;

    @Column(name = "message", nullable = false, length = 300)
    private String message;

    public String getOnlineEntityId()
    {
        return onlineEntityId;
    }

    public void setOnlineEntityId(String onlineEntityId)
    {
        this.onlineEntityId = onlineEntityId;
    }

    public String getVideoId()
    {
        return videoId;
    }

    public void setVideoId(String videoId)
    {
        this.videoId = videoId;
    }

    public String getUserChannelId()
    {
        return userChannelId;
    }

    public void setUserChannelId(String userChannelId)
    {
        this.userChannelId = userChannelId;
    }

    public String getUserSimpleName()
    {
        return userSimpleName;
    }

    public void setUserSimpleName(String userSimpleName)
    {
        this.userSimpleName = userSimpleName;
    }

    public String getUserImageUrl()
    {
        return userImageUrl;
    }

    public void setUserImageUrl(String userImageUrl)
    {
        this.userImageUrl = userImageUrl;
    }

    public Instant getPostedTimestamp()
    {
        return postedTimestamp;
    }

    public void setPostedTimestamp(Instant postedTimestamp)
    {
        this.postedTimestamp = postedTimestamp;
    }

    public Instant getVideoTimestamp()
    {
        return videoTimestamp;
    }

    public void setVideoTimestamp(Instant videoTimestamp)
    {
        this.videoTimestamp = videoTimestamp;
    }

    public String getMessage()
    {
        return message;
    }

    public void setMessage(String message)
    {
        this.message = message;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getOnlineEntityId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getOnlineEntityId();
    }
}