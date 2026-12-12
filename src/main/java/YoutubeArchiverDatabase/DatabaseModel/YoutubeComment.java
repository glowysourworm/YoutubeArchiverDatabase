package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "youtubecomment", schema = "youtubearchiver")
public class YoutubeComment extends YoutubeArchiverEntityBase
{
    @Id
    @ColumnDefault("''")
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @Column(name = "parentId")
    private String parentId;

    @Column(name = "userId", nullable = false)
    private String userId;

    @Column(name = "channelId", nullable = false)
    private String channelId;

    @ColumnDefault("''")
    @Column(name = "videoId", nullable = false)
    private String videoId;

    @Column(name = "text", length = 10000)
    private String text;

    public String getOnlineEntityId()
    {
        return onlineEntityId;
    }

    public void setOnlineEntityId(String onlineEntityId)
    {
        this.onlineEntityId = onlineEntityId;
    }

    public String getParentId()
    {
        return parentId;
    }

    public void setParentId(String parentId)
    {
        this.parentId = parentId;
    }

    public String getUserId()
    {
        return userId;
    }

    public void setUserId(String userId)
    {
        this.userId = userId;
    }

    public String getChannelId()
    {
        return channelId;
    }

    public void setChannelId(String channelId)
    {
        this.channelId = channelId;
    }

    public String getVideoId()
    {
        return videoId;
    }

    public void setVideoId(String videoId)
    {
        this.videoId = videoId;
    }

    public String getText()
    {
        return text;
    }

    public void setText(String text)
    {
        this.text = text;
    }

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
        return this.getOnlineEntityId();
    }
}