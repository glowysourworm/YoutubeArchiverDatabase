package YoutubeArchiverDatabase.Service.ServiceModel;

public class YoutubeVideoDescriptionResult extends YoutubeDownloaderResult
{
    public YoutubeVideoDescriptionResult(String description)
    {
        super(description, description != null);
    }

    public String GetDescription()
    {
        return (String)this.payload;
    }
}
