package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Action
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

    @JsonProperty("addChatItemAction")
    public AddChatItemAction getAddChatItemAction()
    {
        return this.addChatItemAction;
    }

    public void setAddChatItemAction(AddChatItemAction addChatItemAction)
    {
        this.addChatItemAction = addChatItemAction;
    }

    AddChatItemAction addChatItemAction;
}
