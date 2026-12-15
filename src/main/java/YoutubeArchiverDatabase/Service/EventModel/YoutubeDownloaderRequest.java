package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

/// Data to call the YoutubeDownloaderRunner
public class YoutubeDownloaderRequest
{
    private YoutubeDownloaderRunType runType;
    private YoutubeDownloaderBrowserType browserType;
    private String videoId;
    private String channelId;

    private boolean includeMetadataComments;
    private boolean includeMetadataDescription;
    private boolean includeMetadataSubtitles;

    private YoutubeDownloaderRequest(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType,
                                     String videoId, String channelId, boolean includeMetadataComments,
                                     boolean includeMetadataDescription, boolean includeMetadataSubtitles)
    {
        this.runType = runType;
        this.browserType = browserType;
        this.videoId = videoId;
        this.channelId = channelId;
        this.includeMetadataComments = includeMetadataComments;
        this.includeMetadataDescription = includeMetadataDescription;
        this.includeMetadataSubtitles = includeMetadataSubtitles;

    }
    public static YoutubeDownloaderRequest Video(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType, String videoId)
    {
        return new YoutubeDownloaderRequest(runType, browserType, videoId, null, false, false, false);
    }
    public static YoutubeDownloaderRequest Channel(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType, String channelId)
    {
        return new YoutubeDownloaderRequest(runType, browserType, null, channelId, false, false, false);
    }
    public static YoutubeDownloaderRequest FromServiceRunner(ServiceRunner runner, YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType)
    {
        switch (runType)
        {
            case YoutubeDownloaderRunType.VideoMetadata:
            case YoutubeDownloaderRunType.VideoComments:
            case YoutubeDownloaderRunType.VideoLiveChat:
            case YoutubeDownloaderRunType.VideoDescription:
            case YoutubeDownloaderRunType.VideoSubtitleList:
            case YoutubeDownloaderRunType.VideoDownload:
            case YoutubeDownloaderRunType.VideoAudioDownload:
                return new YoutubeDownloaderRequest(runType, browserType, runner.getTargetId(), null, runner.getIncludeComments(), runner.getIncludeDescription(), runner.getIncludeSubtitles());
            case YoutubeDownloaderRunType.ChannelVideoList:
                return new YoutubeDownloaderRequest(runType, browserType, null, runner.getTargetId(), runner.getIncludeComments(), runner.getIncludeDescription(), runner.getIncludeSubtitles());
            default:
                throw new  IllegalArgumentException("Unknown runType: " + runType);
        }
    }

    public YoutubeDownloaderRunType getRunType()
    {
        return this.runType;
    }
    public void setRunType(YoutubeDownloaderRunType runType)
    {
        this.runType = runType;
    }
    public YoutubeDownloaderBrowserType getBrowserType()
    {
        return this.browserType;
    }
    public String getVideoId()
    {
        return this.videoId;
    }
    public String getChannelId()
    {
        return this.channelId;
    }
    public boolean getIncludeComments()
    {
        return this.includeMetadataComments;
    }
    public boolean getIncludeSubtitles()
    {
        return this.includeMetadataSubtitles;
    }
    public boolean getIncludeDescription()
    {
        return this.includeMetadataDescription;
    }
}
