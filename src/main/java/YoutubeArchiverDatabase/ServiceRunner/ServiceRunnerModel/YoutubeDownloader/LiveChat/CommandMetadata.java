package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CommandMetadata
{
    @JsonProperty("webCommandMetadata")
    public WebCommandMetadata getWebCommandMetadata()
    {
        return this.webCommandMetadata;
    }

    public void setWebCommandMetadata(WebCommandMetadata webCommandMetadata)
    {
        this.webCommandMetadata = webCommandMetadata;
    }

    WebCommandMetadata webCommandMetadata;
}
