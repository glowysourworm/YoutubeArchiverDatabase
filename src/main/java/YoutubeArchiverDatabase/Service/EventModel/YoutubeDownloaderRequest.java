package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerChannel;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

/// Data to call the YoutubeDownloaderRunner
public class YoutubeDownloaderRequest
{
    private YoutubeDownloaderRunType runType;
    private YoutubeDownloaderBrowserType browserType;
    private String videoId;
    private String channelId;
    private String channelName;

    private boolean includeMetadataComments;
    private boolean includeMetadataDescription;
    private boolean includeMetadataSubtitles;

    private YoutubeDownloaderRequest(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType,
                                     String videoId, String channelId, String channelName, boolean includeMetadataComments,
                                     boolean includeMetadataDescription, boolean includeMetadataSubtitles)
    {
        this.runType = runType;
        this.browserType = browserType;
        this.videoId = videoId;
        this.channelId = channelId;
        this.channelName = channelName;
        this.includeMetadataComments = includeMetadataComments;
        this.includeMetadataDescription = includeMetadataDescription;
        this.includeMetadataSubtitles = includeMetadataSubtitles;

    }
    public static YoutubeDownloaderRequest Video(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType, String videoId)
    {
        return new YoutubeDownloaderRequest(runType, browserType, videoId, null, null, false, false, false);
    }
    public static YoutubeDownloaderRequest ChannelId(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType, String channelId)
    {
        return new YoutubeDownloaderRequest(runType, browserType, null, channelId, null, false, false, false);
    }
    public static YoutubeDownloaderRequest ChannelName(YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType, String channelName)
    {
        return new YoutubeDownloaderRequest(runType, browserType, null, null, channelName, false, false, false);
    }
    public static YoutubeDownloaderRequest FromServiceRunner(ServiceRunnerVideo runner, YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType)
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
                return new YoutubeDownloaderRequest(runType, browserType, runner.videoId, null, null, runner.includeComments, runner.includeDescription, runner.includeSubtitles);
            case YoutubeDownloaderRunType.ChannelVideoList:
            default:
                throw new  IllegalArgumentException("Unknown or invalid runType (double check video / channel): " + runType);
        }
    }
    public static YoutubeDownloaderRequest FromServiceRunner(ServiceRunnerChannel runner, YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType)
    {
        switch (runType)
        {
            case YoutubeDownloaderRunType.ChannelVideoList:
                return new YoutubeDownloaderRequest(runType, browserType, null, runner.channelId, null, false, false, false);
            case YoutubeDownloaderRunType.VideoMetadata:
            case YoutubeDownloaderRunType.VideoComments:
            case YoutubeDownloaderRunType.VideoLiveChat:
            case YoutubeDownloaderRunType.VideoDescription:
            case YoutubeDownloaderRunType.VideoSubtitleList:
            case YoutubeDownloaderRunType.VideoDownload:
            case YoutubeDownloaderRunType.VideoAudioDownload:
            default:
                throw new  IllegalArgumentException("Unknown runType or invalid runType (double check video / channel): " + runType);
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
    public String getChannelName() { return this.channelName; }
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
