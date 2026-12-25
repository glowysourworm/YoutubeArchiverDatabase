package YoutubeArchiverDatabase.Service.ServiceModel;

import java.nio.file.Path;

public class YoutubeMediaDownloadResult extends YoutubeDownloaderResult
{
    private final boolean isAudioOnly;

    public YoutubeMediaDownloadResult(Path mediaFile, boolean isAudioOnly)
    {
        super(mediaFile, mediaFile != null);

        this.isAudioOnly = isAudioOnly;
    }

    public Path GetMediaFile()
    {
        return (Path)this.payload;
    }

    public boolean GetIsAudioOnly()
    {
        return this.isAudioOnly;
    }
}
