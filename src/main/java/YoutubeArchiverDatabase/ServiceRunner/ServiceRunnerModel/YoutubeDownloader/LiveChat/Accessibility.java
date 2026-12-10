package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Accessibility
{
    @JsonProperty("accessibilityData")
    public AccessibilityData getAccessibilityData()
    {
        return this.accessibilityData;
    }

    public void setAccessibilityData(AccessibilityData accessibilityData)
    {
        this.accessibilityData = accessibilityData;
    }

    AccessibilityData accessibilityData;
}
