package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Subtitles;

import java.util.List;

public class YoutubeVideoSubtitlesCompleteEvent extends YoutubeDownloaderResponse<List<Subtitles>>
{
    public YoutubeVideoSubtitlesCompleteEvent(List<Subtitles> payload, boolean result)
    {
        super(payload, result);
    }
}
