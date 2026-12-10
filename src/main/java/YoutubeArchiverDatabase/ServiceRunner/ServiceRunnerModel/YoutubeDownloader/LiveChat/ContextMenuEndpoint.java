package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ContextMenuEndpoint
{
    @JsonProperty("clickTrackingParams")
    public String getClickTrackingParams()
    {
        return this.clickTrackingParams;
    }

    public void setClickTrackingParams(String clickTrackingParams)
    {
        this.clickTrackingParams = clickTrackingParams;
    }

    String clickTrackingParams;

    @JsonProperty("commandMetadata")
    public CommandMetadata getCommandMetadata()
    {
        return this.commandMetadata;
    }

    public void setCommandMetadata(CommandMetadata commandMetadata)
    {
        this.commandMetadata = commandMetadata;
    }

    CommandMetadata commandMetadata;

    @JsonProperty("liveChatItemContextMenuEndpoint")
    public LiveChatItemContextMenuEndpoint getLiveChatItemContextMenuEndpoint()
    {
        return this.liveChatItemContextMenuEndpoint;
    }

    public void setLiveChatItemContextMenuEndpoint(LiveChatItemContextMenuEndpoint liveChatItemContextMenuEndpoint)
    {
        this.liveChatItemContextMenuEndpoint = liveChatItemContextMenuEndpoint;
    }

    LiveChatItemContextMenuEndpoint liveChatItemContextMenuEndpoint;
}
