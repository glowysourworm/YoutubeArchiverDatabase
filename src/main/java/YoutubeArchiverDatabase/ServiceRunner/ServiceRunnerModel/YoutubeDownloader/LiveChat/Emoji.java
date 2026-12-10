package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;

public class Emoji
{
    @JsonProperty("emojiId")
    public String getEmojiId()
    {
        return this.emojiId;
    }

    public void setEmojiId(String emojiId)
    {
        this.emojiId = emojiId;
    }

    String emojiId;

    @JsonProperty("shortcuts")
    public ArrayList<String> getShortcuts()
    {
        return this.shortcuts;
    }

    public void setShortcuts(ArrayList<String> shortcuts)
    {
        this.shortcuts = shortcuts;
    }

    ArrayList<String> shortcuts;

    @JsonProperty("searchTerms")
    public ArrayList<String> getSearchTerms()
    {
        return this.searchTerms;
    }

    public void setSearchTerms(ArrayList<String> searchTerms)
    {
        this.searchTerms = searchTerms;
    }

    ArrayList<String> searchTerms;

    @JsonProperty("image")
    public Image getImage()
    {
        return this.image;
    }

    public void setImage(Image image)
    {
        this.image = image;
    }

    Image image;

    @JsonProperty("supportsSkinTone")
    public boolean getSupportsSkinTone()
    {
        return this.supportsSkinTone;
    }

    public void setSupportsSkinTone(boolean supportsSkinTone)
    {
        this.supportsSkinTone = supportsSkinTone;
    }

    boolean supportsSkinTone;

    @JsonProperty("variantIds")
    public ArrayList<String> getVariantIds()
    {
        return this.variantIds;
    }

    public void setVariantIds(ArrayList<String> variantIds)
    {
        this.variantIds = variantIds;
    }

    ArrayList<String> variantIds;

    @JsonProperty("isCustomEmoji")
    public boolean getIsCustomEmoji()
    {
        return this.isCustomEmoji;
    }

    public void setIsCustomEmoji(boolean isCustomEmoji)
    {
        this.isCustomEmoji = isCustomEmoji;
    }

    boolean isCustomEmoji;
}
