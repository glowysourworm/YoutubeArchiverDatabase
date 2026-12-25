package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Subtitles;

import java.util.List;

public class YoutubeVideoSubtitlesResult extends YoutubeDownloaderResult
{
    public YoutubeVideoSubtitlesResult(List<Subtitles> subtitles)
    {
        super(subtitles, subtitles != null);
    }

    public List<Subtitles> GetSubtitles()
    {
        return (List<Subtitles>) this.payload;
    }
}
