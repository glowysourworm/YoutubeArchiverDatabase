package YoutubeArchiverDatabase.Service.EventModel;

import java.nio.file.Path;

public class YoutubeAudioDownloadCompleteEvent extends YoutubeDownloaderResponse<Path>
{
    public YoutubeAudioDownloadCompleteEvent(Path payload, boolean result)
    {
        super(payload, result);
    }
}
