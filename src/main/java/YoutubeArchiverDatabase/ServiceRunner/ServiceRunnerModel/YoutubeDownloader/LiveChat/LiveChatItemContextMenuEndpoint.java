package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LiveChatItemContextMenuEndpoint
{
    @JsonProperty("params")
    public String getParams()
    {
        return this.params;
    }

    public void setParams(String params)
    {
        this.params = params;
    }

    String params;
}
