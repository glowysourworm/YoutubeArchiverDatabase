package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Run
{
    @JsonProperty("text")
    public String getText()
    {
        return this.text;
    }

    public void setText(String text)
    {
        this.text = text;
    }

    String text;

    @JsonProperty("emoji")
    public Emoji getEmoji()
    {
        return this.emoji;
    }

    public void setEmoji(Emoji emoji)
    {
        this.emoji = emoji;
    }

    Emoji emoji;
}
