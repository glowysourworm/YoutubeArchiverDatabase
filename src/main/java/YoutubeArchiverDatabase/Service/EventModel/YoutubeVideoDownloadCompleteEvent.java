package YoutubeArchiverDatabase.Service.EventModel;

import java.nio.file.Path;

public class YoutubeVideoDownloadCompleteEvent extends YoutubeDownloaderResponse<Path>
{

    public YoutubeVideoDownloadCompleteEvent(Path payload, boolean result)
    {
        super(payload, result);
    }
}
