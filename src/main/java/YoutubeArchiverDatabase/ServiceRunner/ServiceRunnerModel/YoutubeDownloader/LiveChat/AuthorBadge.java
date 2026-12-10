package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthorBadge
{
    @JsonProperty("liveChatAuthorBadgeRenderer")
    public LiveChatAuthorBadgeRenderer getLiveChatAuthorBadgeRenderer()
    {
        return this.liveChatAuthorBadgeRenderer;
    }

    public void setLiveChatAuthorBadgeRenderer(LiveChatAuthorBadgeRenderer liveChatAuthorBadgeRenderer)
    {
        this.liveChatAuthorBadgeRenderer = liveChatAuthorBadgeRenderer;
    }

    LiveChatAuthorBadgeRenderer liveChatAuthorBadgeRenderer;
}
