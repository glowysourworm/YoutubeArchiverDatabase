package YoutubeArchiverDatabase.Service.EventModel;

public class YoutubeVideoDescriptionCompleteEvent extends YoutubeDownloaderResponse<String>
{
    public YoutubeVideoDescriptionCompleteEvent(String payload, boolean result)
    {
        super(payload, result);
    }
}
