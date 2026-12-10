package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TimestampText
{
    @JsonProperty("simpleText")
    public String getSimpleText()
    {
        return this.simpleText;
    }

    public void setSimpleText(String simpleText)
    {
        this.simpleText = simpleText;
    }

    String simpleText;
}
