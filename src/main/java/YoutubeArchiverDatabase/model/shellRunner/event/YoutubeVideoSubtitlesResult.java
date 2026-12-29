package YoutubeArchiverDatabase.model.shellRunner.event;

import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.Subtitles;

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
