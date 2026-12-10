package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;

public class LiveChatTextMessageRenderer
{
    Message message;
    AuthorName authorName;
    AuthorPhoto authorPhoto;
    ContextMenuEndpoint contextMenuEndpoint;
    String id;
    String timestampUsec;
    String authorExternalChannelId;
    ContextMenuAccessibility contextMenuAccessibility;
    TimestampText timestampText;
    String trackingParams;
    ArrayList<AuthorBadge> authorBadges;

    @JsonProperty("message")
    public Message getMessage()
    {
        return this.message;
    }

    public void setMessage(Message message)
    {
        this.message = message;
    }



    @JsonProperty("authorName")
    public AuthorName getAuthorName()
    {
        return this.authorName;
    }

    public void setAuthorName(AuthorName authorName)
    {
        this.authorName = authorName;
    }

    @JsonProperty("authorPhoto")
    public AuthorPhoto getAuthorPhoto()
    {
        return this.authorPhoto;
    }

    public void setAuthorPhoto(AuthorPhoto authorPhoto)
    {
        this.authorPhoto = authorPhoto;
    }

    @JsonProperty("contextMenuEndpoint")
    public ContextMenuEndpoint getContextMenuEndpoint()
    {
        return this.contextMenuEndpoint;
    }

    public void setContextMenuEndpoint(ContextMenuEndpoint contextMenuEndpoint)
    {
        this.contextMenuEndpoint = contextMenuEndpoint;
    }

    @JsonProperty("id")
    public String getId()
    {
        return this.id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    @JsonProperty("timestampUsec")
    public String getTimestampUsec()
    {
        return this.timestampUsec;
    }

    public void setTimestampUsec(String timestampUsec)
    {
        this.timestampUsec = timestampUsec;
    }

    @JsonProperty("authorExternalChannelId")
    public String getAuthorExternalChannelId()
    {
        return this.authorExternalChannelId;
    }

    public void setAuthorExternalChannelId(String authorExternalChannelId)
    {
        this.authorExternalChannelId = authorExternalChannelId;
    }

    @JsonProperty("contextMenuAccessibility")
    public ContextMenuAccessibility getContextMenuAccessibility()
    {
        return this.contextMenuAccessibility;
    }

    public void setContextMenuAccessibility(ContextMenuAccessibility contextMenuAccessibility)
    {
        this.contextMenuAccessibility = contextMenuAccessibility;
    }

    @JsonProperty("timestampText")
    public TimestampText getTimestampText()
    {
        return this.timestampText;
    }

    public void setTimestampText(TimestampText timestampText)
    {
        this.timestampText = timestampText;
    }

    @JsonProperty("trackingParams")
    public String getTrackingParams()
    {
        return this.trackingParams;
    }

    public void setTrackingParams(String trackingParams)
    {
        this.trackingParams = trackingParams;
    }

    @JsonProperty("authorBadges")
    public ArrayList<AuthorBadge> getAuthorBadges()
    {
        return this.authorBadges;
    }

    public void setAuthorBadges(ArrayList<AuthorBadge> authorBadges)
    {
        this.authorBadges = authorBadges;
    }


}
