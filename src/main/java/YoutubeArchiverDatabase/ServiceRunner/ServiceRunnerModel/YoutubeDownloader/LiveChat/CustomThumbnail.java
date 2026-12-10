package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;

public class CustomThumbnail
{
    @JsonProperty("thumbnails")
    public ArrayList<Thumbnail> getThumbnails()
    {
        return this.thumbnails;
    }

    public void setThumbnails(ArrayList<Thumbnail> thumbnails)
    {
        this.thumbnails = thumbnails;
    }

    ArrayList<Thumbnail> thumbnails;
}
