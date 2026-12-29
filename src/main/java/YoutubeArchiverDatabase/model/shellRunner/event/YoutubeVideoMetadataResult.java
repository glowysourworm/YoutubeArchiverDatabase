package YoutubeArchiverDatabase.model.shellRunner.event;

import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

public class YoutubeVideoMetadataResult extends YoutubeDownloaderResult
{
    public YoutubeVideoMetadataResult(YoutubeVideoMetadata metadata)
    {
        super(metadata, metadata != null);
    }

    public YoutubeVideoMetadata GetMetadata()
    {
        return (YoutubeVideoMetadata) this.payload;
    }
}
