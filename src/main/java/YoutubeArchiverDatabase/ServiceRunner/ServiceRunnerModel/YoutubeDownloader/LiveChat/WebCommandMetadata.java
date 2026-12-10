package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WebCommandMetadata
{
    @JsonProperty("ignoreNavigation")
    public boolean getIgnoreNavigation()
    {
        return this.ignoreNavigation;
    }

    public void setIgnoreNavigation(boolean ignoreNavigation)
    {
        this.ignoreNavigation = ignoreNavigation;
    }

    boolean ignoreNavigation;
}
