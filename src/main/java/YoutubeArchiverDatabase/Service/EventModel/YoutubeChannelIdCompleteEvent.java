package YoutubeArchiverDatabase.Service.EventModel;

public class YoutubeChannelIdCompleteEvent extends YoutubeDownloaderResponse<String>
{
    public YoutubeChannelIdCompleteEvent(String payload, boolean result)
    {
        super(payload, result);
    }
}
