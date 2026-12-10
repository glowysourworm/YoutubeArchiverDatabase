package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Item
{
    @JsonProperty("liveChatViewerEngagementMessageRenderer")
    public LiveChatViewerEngagementMessageRenderer getLiveChatViewerEngagementMessageRenderer()
    {
        return this.liveChatViewerEngagementMessageRenderer;
    }

    public void setLiveChatViewerEngagementMessageRenderer(
            LiveChatViewerEngagementMessageRenderer liveChatViewerEngagementMessageRenderer)
    {
        this.liveChatViewerEngagementMessageRenderer = liveChatViewerEngagementMessageRenderer;
    }

    LiveChatViewerEngagementMessageRenderer liveChatViewerEngagementMessageRenderer;

    @JsonProperty("liveChatTextMessageRenderer")
    public LiveChatTextMessageRenderer getLiveChatTextMessageRenderer()
    {
        return this.liveChatTextMessageRenderer;
    }

    public void setLiveChatTextMessageRenderer(LiveChatTextMessageRenderer liveChatTextMessageRenderer)
    {
        this.liveChatTextMessageRenderer = liveChatTextMessageRenderer;
    }

    LiveChatTextMessageRenderer liveChatTextMessageRenderer;
}
