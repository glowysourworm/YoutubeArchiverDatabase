package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

/// Data to call the YoutubeDownloaderRunner
public class YoutubeDownloaderRequest
{
    public YoutubeDownloaderRunType runType;
    public YoutubeDownloaderBrowserType browserType;
    public String videoId;
    public String channelId;
    public String channelName;
    public String channelUrl;

    public boolean includeMetadataComments;
    public boolean includeMetadataDescription;
    public boolean includeMetadataSubtitles;
}
