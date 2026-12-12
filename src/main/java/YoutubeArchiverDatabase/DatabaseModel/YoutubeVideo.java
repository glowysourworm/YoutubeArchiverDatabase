package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "youtubevideo", schema = "youtubearchiver")
public class YoutubeVideo extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @Column(name = "channelId", nullable = false)
    private String channelId;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "imageURL", length = 3000)
    private String imageURL;

    public String getOnlineEntityId()
    {
        return onlineEntityId;
    }

    public void setOnlineEntityId(String onlineEntityId)
    {
        this.onlineEntityId = onlineEntityId;
    }

    public String getChannelId()
    {
        return channelId;
    }

    public void setChannelId(String channelId)
    {
        this.channelId = channelId;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getImageURL()
    {
        return imageURL;
    }

    public void setImageURL(String imageURL)
    {
        this.imageURL = imageURL;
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
        return this.getTitle();
    }
}