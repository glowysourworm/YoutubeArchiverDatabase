package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthorName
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
