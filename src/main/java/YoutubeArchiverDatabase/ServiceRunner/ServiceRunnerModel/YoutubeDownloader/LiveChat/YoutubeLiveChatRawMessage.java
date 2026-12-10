package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class YoutubeLiveChatRawMessage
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

    @JsonProperty("replayChatItemAction")
    public ReplayChatItemAction getReplayChatItemAction()
    {
        return this.replayChatItemAction;
    }

    public void setReplayChatItemAction(ReplayChatItemAction replayChatItemAction)
    {
        this.replayChatItemAction = replayChatItemAction;
    }

    ReplayChatItemAction replayChatItemAction;
}
