package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ContextMenuAccessibility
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
