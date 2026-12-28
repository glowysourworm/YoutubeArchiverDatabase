package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.*;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Subtitles;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.ServiceRunner.*;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.nio.file.Path;
import java.util.List;

public class YoutubeDownloaderService implements IYoutubeArchiverInitializer
{
    // Application Configuration
    private YoutubeArchiverConfiguration configuration;

    public YoutubeDownloaderService()
    {
    }

    public boolean Initialize(YoutubeArchiverConfiguration configuration)
    {
        if (IsInitialized())
            throw new IllegalStateException("Service Already Initialized");

        this.configuration = configuration;

        return true;
    }

    public boolean IsInitialized()
    {
        return this.configuration != null;
    }

    public YoutubeDownloaderResult ExecuteRequest(YoutubeDownloaderRequest request)
    {
        if (!this.IsInitialized())
            throw new IllegalStateException("Service Not Initialized");

        return ExecuteRequestImpl(request);
    }

    private YoutubeDownloaderResult ExecuteRequestImpl(YoutubeDownloaderRequest request)
    {
        // IServiceRunner -> Notify()
        //
        // The result is handled in the listener code. The EventAggregator forwards the
        // result onward (once the runners have completed)
        //
        YoutubeDownloaderResult result = null;

        try
        {
            switch (request.getRunType())
            {
                case YoutubeDownloaderRunType.VideoMetadata:
                {
                    var runner = new YoutubeVideoMetadataRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeVideoMetadataComplete(runner.GetResult());
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoComments:
                {
                    var runner = new YoutubeVideoCommentsRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeVideoCommentsComplete(runner.GetResult());
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoLiveChat:
                {
                    var runner = new YoutubeVideoLiveChatRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeVideoLiveChatComplete(runner.GetResult());
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoDescription:
                {
                    var runner = new YoutubeVideoDescriptionRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeVideoDescriptionComplete(runner.GetResult());
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoSubtitleList:
                {
                    var runner = new YoutubeVideoSubtitlesRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeVideoSubtitlesComplete(runner.GetResult());
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoDownload:
                {
                    var runner = new YoutubeVideoDownloadRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeMediaDownloadComplete(runner.GetResult(), false);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoAudioDownload:
                {
                    var runner = new YoutubeAudioDownloadRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeMediaDownloadComplete(runner.GetResult(), true);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.ChannelVideoList:
                {
                    var runner = new YoutubeChannelVideoListRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeChannelVideoListComplete(runner.GetResult());
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.ChannelId:
                {
                    var runner = new YoutubeChannelIdRunner(this.configuration);
                    runner.Initialize(request);
                    runner.Execute();
                    result = ProcessYoutubeChannelIdComplete(runner.GetResult());
                    runner = null;
                }
                break;
                default:
                    throw new EnumConstantNotPresentException(YoutubeDownloaderRunType.class,  request.getRunType().toString());
            }
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error executing youtube downloader", e).Publish();
        }

        return result;
    }

    private YoutubeMediaDownloadResult ProcessYoutubeMediaDownloadComplete(Path mediaFilePath, boolean isAudioOnly)
    {
        return new YoutubeMediaDownloadResult(mediaFilePath, isAudioOnly);
    }
    private YoutubeChannelVideoListResult ProcessYoutubeChannelVideoListComplete(List<String> videoIds)
    {
        return new YoutubeChannelVideoListResult(videoIds);
    }
    private YoutubeChannelIdResult ProcessYoutubeChannelIdComplete(String channelId)
    {
        return new YoutubeChannelIdResult(channelId);
    }
    private YoutubeVideoCommentsResult ProcessYoutubeVideoCommentsComplete(List<Comment> comments)
    {
        return new YoutubeVideoCommentsResult(comments);
    }
    private YoutubeVideoLiveChatResult ProcessYoutubeVideoLiveChatComplete(YoutubeLiveChat youtubeLiveChat)
    {
        return new YoutubeVideoLiveChatResult(youtubeLiveChat);
    }
    private YoutubeVideoDescriptionResult ProcessYoutubeVideoDescriptionComplete(String description)
    {
        return new YoutubeVideoDescriptionResult(description);
    }
    private YoutubeVideoMetadataResult ProcessYoutubeVideoMetadataComplete(YoutubeVideoMetadata metadata)
    {
         return new YoutubeVideoMetadataResult(metadata);
    }
    private YoutubeVideoSubtitlesResult ProcessYoutubeVideoSubtitlesComplete(List<Subtitles> subtitles)
    {
        return new YoutubeVideoSubtitlesResult(subtitles);
    }
}
