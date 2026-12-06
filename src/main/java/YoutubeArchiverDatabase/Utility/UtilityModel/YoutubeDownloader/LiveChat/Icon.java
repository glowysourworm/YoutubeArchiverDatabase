package YoutubeArchiverDatabase.Utility.UtilityModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Icon
{
    @JsonProperty("iconType")
    public String getIconType()
    {
        return this.iconType;
    }

    public void setIconType(String iconType)
    {
        this.iconType = iconType;
    }

    String iconType;
}
