package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LiveChatAuthorBadgeRenderer
{
    @JsonProperty("icon")
    public Icon getIcon()
    {
        return this.icon;
    }

    public void setIcon(Icon icon)
    {
        this.icon = icon;
    }

    Icon icon;

    @JsonProperty("tooltip")
    public String getTooltip()
    {
        return this.tooltip;
    }

    public void setTooltip(String tooltip)
    {
        this.tooltip = tooltip;
    }

    String tooltip;

    @JsonProperty("accessibility")
    public Accessibility getAccessibility()
    {
        return this.accessibility;
    }

    public void setAccessibility(Accessibility accessibility)
    {
        this.accessibility = accessibility;
    }

    Accessibility accessibility;

    @JsonProperty("customThumbnail")
    public CustomThumbnail getCustomThumbnail()
    {
        return this.customThumbnail;
    }

    public void setCustomThumbnail(CustomThumbnail customThumbnail)
    {
        this.customThumbnail = customThumbnail;
    }

    CustomThumbnail customThumbnail;
}
