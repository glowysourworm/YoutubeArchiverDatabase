package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LiveChatViewerEngagementMessageRenderer
{
    @JsonProperty("id")
    public String getId()
    {
        return this.id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    String id;

    @JsonProperty("timestampUsec")
    public String getTimestampUsec()
    {
        return this.timestampUsec;
    }

    public void setTimestampUsec(String timestampUsec)
    {
        this.timestampUsec = timestampUsec;
    }

    String timestampUsec;

    @JsonProperty("icon")
    public Icon getIcon()
    {
        return this.icon;
    }

    public void setIcon(Icon icon)
    {
        this.icon = icon;
    }

    Icon icon;

    @JsonProperty("message")
    public Message getMessage()
    {
        return this.message;
    }

    public void setMessage(Message message)
    {
        this.message = message;
    }

    Message message;

    @JsonProperty("trackingParams")
    public String getTrackingParams()
    {
        return this.trackingParams;
    }

    public void setTrackingParams(String trackingParams)
    {
        this.trackingParams = trackingParams;
    }

    String trackingParams;
}
