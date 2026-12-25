package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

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
