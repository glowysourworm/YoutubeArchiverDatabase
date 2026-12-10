package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

public class YoutubeVideoMetadataCompleteEvent extends YoutubeDownloaderResponse<YoutubeVideoMetadata>
{
    public YoutubeVideoMetadataCompleteEvent(YoutubeVideoMetadata payload, boolean result)
    {
        super(payload, result);
    }
}
