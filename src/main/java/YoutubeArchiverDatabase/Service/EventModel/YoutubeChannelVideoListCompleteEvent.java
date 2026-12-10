package YoutubeArchiverDatabase.Service.EventModel;

import java.util.List;

public class YoutubeChannelVideoListCompleteEvent extends YoutubeDownloaderResponse<List<String>>
{
    public YoutubeChannelVideoListCompleteEvent(List<String> payload, boolean result)
    {
        super(payload, result);
    }
}
