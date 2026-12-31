package YoutubeArchiverDatabase.service;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.model.shellRunner.event.*;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.service.model.ServiceRunnerResult;
import YoutubeArchiverDatabase.utility.ApplicationHelpers;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import YoutubeArchiverDatabase.utility.MathHelpers;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

/// Application service that corresponds to the ServiceRunner entity in the
/// database. Each type of "service runner" is enumerated in the ServiceRunnerTypes
/// enumeration. This service is meant to complete all necessary steps in the run;
/// document the results; store them in the database; and notify the user that the
/// run is complete.
public class YoutubeServiceRunner implements IYoutubeServiceRunner
{
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final YoutubeArchiverEntityService youtubeEntityService;

    public YoutubeServiceRunner(YoutubeArchiverConfiguration configuration, YoutubeDownloaderService youtubeDownloaderService, YoutubeArchiverEntityService youtubeEntityService)
    {
        this.configuration = configuration;
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeEntityService = youtubeEntityService;

    }

    @Override
    public ServiceRunnerResult<VideoView> RunVideo(ServiceRunnerVideo serviceRunner) throws IllegalArgumentException
    {
        // Start...
        var startTime = Instant.now();

        var runnerResult = true;
        var entityResult = EntityResult.Default();

        var metadataFormat = "Metadata(%1b|%2b|%3b)";
        var commentsFormat = "Comments(%1b|%2b|%3b)";
        var liveChatFormat = "LiveChat(%1b|%2b|%3b)";
        var mediaFileFormat = "Media File(%1b|%2b|%3b)";
        var subtitlesFileFormat = "Subtitles (info)(%1b|%2b|%3b)";
        var formatsFileFormat = "Formats (info)(%1b|%2b|%3b)";
        var descriptionFileFormat = "Description(%1b|%2b|%3b)";
        var optionsFormat = "Option(available | requested | successful):  %1s %2s %3s %4s %5s %6s %7s";

        YoutubeVideoMetadataResult metadataResult = null;
        YoutubeVideoLiveChatResult liveChatResult = null;
        YoutubeMediaDownloadResult mediaResult = null;

        // Create Request
        var request = YoutubeDownloaderRequest.FromServiceRunner(serviceRunner, YoutubeDownloaderRunType.VideoMetadata, YoutubeDownloaderBrowserType.Firefox);

        // Video Metadata
        metadataResult = (YoutubeVideoMetadataResult)this.youtubeDownloaderService.ExecuteRequest(request);

        if (metadataResult == null)
            return new ServiceRunnerResult<>(false, "Youtube Downloader Service failed", null);

        runnerResult &= metadataResult.GetResult();

        // Success (Metadata)
        if (metadataResult.GetResult())
        {
            var metadata = metadataResult.GetMetadata();

            // -> Apply YoutubeVideoMetadata:  YoutubeVideo, YoutubeVideoExtension, YoutubeComment
            entityResult.Merge(this.youtubeEntityService.ApplyMetadataResult(metadata));

            // -> Live Chat
            if ((metadata.is_live || metadata.was_live) && serviceRunner.includeLiveChat)
            {
                // Update Run Type (video ID already set)
                request.setRunType(YoutubeDownloaderRunType.VideoLiveChat);
                liveChatResult = (YoutubeVideoLiveChatResult)this.youtubeDownloaderService.ExecuteRequest(request);

                // Success (Live Chat)
                if (liveChatResult.GetResult())
                {
                    entityResult.Merge(this.youtubeEntityService.ApplyLiveChatResult(liveChatResult.GetLiveChat()));
                }
            }

            // -> Audio Download
            if (serviceRunner.includeMediaFile &&
                serviceRunner.audioOnly)
            {
                // Update Run Type: Audio (only) Media
                request.setRunType(YoutubeDownloaderRunType.VideoAudioDownload);
                mediaResult = (YoutubeMediaDownloadResult)this.youtubeDownloaderService.ExecuteRequest(request);

                // Success (Audio Download)
                if (mediaResult.GetResult())
                {
                    entityResult.Merge(this.youtubeEntityService.ApplyMediaDownloadResult(serviceRunner.videoId, mediaResult.GetMediaFile(), mediaResult.GetIsAudioOnly()));
                }
            }

            // -> Video Download
            else if (serviceRunner.includeMediaFile)
            {
                // Update Run Type: Audio (only) Media
                request.setRunType(YoutubeDownloaderRunType.VideoDownload);
                mediaResult = (YoutubeMediaDownloadResult)this.youtubeDownloaderService.ExecuteRequest(request);

                // Success (Video Download)
                if (mediaResult.GetResult())
                {
                    entityResult.Merge(this.youtubeEntityService.ApplyMediaDownloadResult(serviceRunner.videoId, mediaResult.GetMediaFile(), mediaResult.GetIsAudioOnly()));
                }
            }
        }

        // Calculate Result
        var metadata = metadataResult != null ? metadataResult.GetMetadata() : null;

        var liveChatAvailable = metadata != null &&
                                (metadata.is_live || metadata.was_live);

        var subtitlesAvailable = metadata != null &&
                                 metadata.subtitles != null &&
                                 metadata.subtitles.formats != null &&
                                !metadata.subtitles.formats.isEmpty();

        var subtitlesResult = metadata != null && metadata.subtitles != null && metadata.subtitles.formats != null && !metadata.subtitles.formats.isEmpty();

        var metadataMessage = String.format(metadataFormat, true, true, metadataResult.GetResult());
        var commentsMessage = String.format(commentsFormat, true, serviceRunner.includeComments, metadataResult.GetResult());
        var liveChatMessage = String.format(liveChatFormat, liveChatAvailable, serviceRunner.includeLiveChat, liveChatResult != null && liveChatResult.GetResult());
        var mediaFileMessage = String.format(mediaFileFormat, true, serviceRunner.includeMediaFile, mediaResult != null && mediaResult.GetResult());
        var subtitlesMessage = String.format(subtitlesFileFormat, subtitlesAvailable, serviceRunner.includeSubtitles, subtitlesResult);
        var formatsFileMessage = String.format(formatsFileFormat, true, serviceRunner.includeFormats, metadataResult.GetResult());
        var descriptionMessage = String.format(descriptionFileFormat, true, serviceRunner.includeDescription, metadataResult.GetResult());

        var resultMessage = String.format(optionsFormat,
                                          metadataMessage,
                                          commentsMessage,
                                          liveChatMessage,
                                          mediaFileMessage,
                                          subtitlesMessage,
                                          formatsFileMessage,
                                          descriptionMessage);

        // Commit Service Runner Results
        CompleteRunner(serviceRunner, startTime, runnerResult, resultMessage);

        // Get VideoView (new data)
        var video = this.youtubeEntityService.GetEntity(VideoView.class, serviceRunner.videoId);

        return new ServiceRunnerResult<>(runnerResult, resultMessage, video);
    }

    @Override
    public ServiceRunnerResult<ChannelView> RunChannel(ServiceRunnerChannel serviceRunner)
    {
        // Channel Service Runner:
        //
        // 0) Verify Service Runner; Insert if built from default
        // 1) Downloads Video List
        // 2) Executes Video Service Runner(s)

        var channelStartTime = Instant.now();
        var channelResult = true;
        var channelMessage = "";
        var videosSuccessful = 0;
        var videosError = 0;

        // Create Request (yt-dlp)
        var request = YoutubeDownloaderRequest.FromServiceRunner(serviceRunner, YoutubeDownloaderRunType.ChannelVideoList, YoutubeDownloaderBrowserType.Firefox);

        // Execute Request (yt-dlp shell runner)
        var result = (YoutubeChannelVideoListResult)this.youtubeDownloaderService.ExecuteRequest(request);
        channelResult &= result.GetResult();

        // Success (Video List)
        if (result.GetResult())
        {
            channelMessage = "Channel result successful:  Video(s) Success=%1d, Video(s) Error=%2d";

            // Run Videos
            for (var videoId : result.GetVideoIds())
            {
                // Clone Service Runner
                var videoRunner = CreateDefaultRunner();

                // Set Video ID (FK)
                videoRunner.id = UUID.randomUUID().toString();
                videoRunner.videoId = videoId;

                var startTime = Instant.now();

                try
                {
                    var videoResult = RunVideo(videoRunner);

                    // Video Runner (Update)
                    CompleteRunner(videoRunner,startTime, videoResult.result, videoResult.resultMessage);

                    if (videoResult.result)
                        videosSuccessful++;
                    else
                        videosError++;

                    channelResult &= videoResult.result;
                }
                catch (Exception e)
                {
                    ApplicationLog.System().Error(e.getMessage(), e).Publish();
                }
            }

            channelMessage = String.format(channelMessage, videosSuccessful, videosError);
        }

        // Failure
        else
        {
            channelMessage = "Channel service runner failed";
            channelResult = false;
        }

        // Get Channel
        var channel = this.youtubeEntityService.GetEntity(ChannelView.class, serviceRunner.channelId);

        // Channel Runner (Update)
        CompleteRunner(serviceRunner, channelStartTime, channelResult, channelMessage);

        return new ServiceRunnerResult<>(channelResult, channelMessage, channel);
    }

    private ServiceRunnerVideo CreateDefaultRunner()
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        // Clone Runner
        return mapper.convertValue(this.configuration.defaultVideoRunner, ServiceRunnerVideo.class);
    }

    /// Updates service runner attempt count, average run time, and returns delta-seconds
    /// number for the run
    /// @param runner Service Runner
    /// @param startTime Initial start time
    /// @return Delta seconds for the run
    private double CompleteRunner(ServiceRunnerVideo runner, Instant startTime, boolean result, String resultMessage)
    {
        var deltaSeconds = Duration.between(startTime, Instant.now()).getSeconds();
        var attemptCount = runner.attemptCount + 1;
        var currentAverage = runner.averageTimeSeconds;

        // Update Running Average
        runner.averageTimeSeconds = MathHelpers.CalculateRunningAverage(currentAverage, deltaSeconds, attemptCount);
        runner.attemptCount = attemptCount;
        runner.lastResult = result;
        runner.lastResultMessage =  resultMessage;
        runner.lastRunDate = Instant.now();
        runner.lastRunTime = LocalTime.ofSecondOfDay(deltaSeconds);

        // -> Add / Update
        this.youtubeEntityService.AddUpdateEntity(ServiceRunnerVideo.class, runner);

        return deltaSeconds;
    }

    /// Updates service runner attempt count, average run time, and returns delta-seconds
    /// number for the run
    /// @param runner Service Runner
    /// @param startTime Initial start time
    /// @return Delta seconds for the run
    private double CompleteRunner(ServiceRunnerChannel runner, Instant startTime, boolean result, String resultMessage)
    {
        var deltaSeconds = Duration.between(startTime, Instant.now()).getSeconds();
        var attemptCount = runner.attemptCount + 1;
        var currentAverage = runner.averageTimeSeconds;

        // Update Running Average
        runner.averageTimeSeconds = MathHelpers.CalculateRunningAverage(currentAverage, deltaSeconds, attemptCount);
        runner.attemptCount = attemptCount;
        runner.lastResult = result;
        runner.lastResultMessage =  resultMessage;
        runner.lastRunDate = Instant.now();
        runner.lastRunTime = LocalTime.ofSecondOfDay(deltaSeconds);

        // -> Add / Update
        this.youtubeEntityService.AddUpdateEntity(ServiceRunnerChannel.class, runner);

        return deltaSeconds;
    }
}
