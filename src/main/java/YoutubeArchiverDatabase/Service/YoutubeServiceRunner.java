package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerType;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Service.EventModel.*;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerModel;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

import java.util.function.Consumer;

/// Application service that corresponds to the ServiceRunner entity in the
/// database. Each type of "service runner" is enumerated in the ServiceRunnerTypes
/// enumeration. This service is meant to complete all necessary steps in the run;
/// document the results; store them in the database; and notify the user that the
/// run is complete.
public class YoutubeServiceRunner implements IYoutubeServiceRunner
{
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final YoutubeEntityService youtubeEntityService;

    // Video Metadata:  User Listeners
    private final ServiceRunnerModel<VideoView> videoModel;
    private final ServiceRunnerModel<ChannelView> channelModel;

    public YoutubeServiceRunner(YoutubeDownloaderService youtubeDownloaderService, YoutubeEntityService youtubeEntityService)
    {
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeEntityService = youtubeEntityService;

        this.videoModel = new ServiceRunnerModel<>(youtubeEntityService);                                   // Performs Database Operations!
        this.channelModel = new ServiceRunnerModel<>(youtubeEntityService);                                 // Performs Database Operations!

        this.youtubeDownloaderService.AddListener_VideoMetadataComplete(this::OnVideoMetadataComplete);
        this.youtubeDownloaderService.AddListener_VideoDownloadComplete(this::OnVideoDownloadComplete);
        this.youtubeDownloaderService.AddListener_AudioDownloadComplete(this::OnAudioDownloadComplete);
        this.youtubeDownloaderService.AddListener_ChannelVideoListComplete(this::OnChannelVideoListComplete);
        this.youtubeDownloaderService.AddListener_VideoLiveChatComplete(this::OnVideoLiveChatComplete);

        // Workflows:
        //
        // Video:   Metadata -> (?) Live Chat(s) -> (?) Video / Audio -> (complete)
        // Channel: Video List -> (complete)
        //
    }

    // -> Video Metadata: Complete
    private void OnVideoMetadataComplete(YoutubeVideoMetadataCompleteEvent event)
    {
        if (!this.videoModel.IsActiveRun())
            throw new IllegalStateException("Active run data interrupted or not stored properly:  YoutubeServiceRunner -> VideoMetadata");

        // -> Apply YoutubeVideoMetadata:  YoutubeVideo, YoutubeVideoExtension, YoutubeComment
        if (event.result)
            this.youtubeEntityService.ApplyMetadataResult(event.payload);

        // Failure!
        else
        {
            // Notify Listeners
            this.videoModel.CompleteRun(event.result,"TODO", null);
            return;
        }

        // -> Live Chat
        if ((event.payload.is_live ||
             event.payload.was_live) &&
             this.videoModel.GetActiveRunner().getIncludeLiveChat())
        {
            // Update Run Type
            this.videoModel.SetActiveRequest(YoutubeDownloaderRunType.VideoLiveChat);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.videoModel.GetActiveRequest());
        }

        // -> Audio Download
        else if (this.videoModel.GetActiveRunner().getIncludeMediaFile() &&
                 this.videoModel.GetActiveRunner().getAudioOnly())
        {
            // Update Run Type: Audio (only) Media
            this.videoModel.SetActiveRequest(YoutubeDownloaderRunType.VideoAudioDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.videoModel.GetActiveRequest());
        }

        // -> Video Download
        else if (this.videoModel.GetActiveRunner().getIncludeMediaFile())
        {
            // Update Run Type: Audio (only) Media
            this.videoModel.SetActiveRequest(YoutubeDownloaderRunType.VideoDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.videoModel.GetActiveRequest());
        }

        // Complete Run: Success based on last shell runner
        else
        {
            var request = this.videoModel.GetActiveRequest();

            // Fetch Result
            var videoView = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

            // Notify Listeners
            this.videoModel.CompleteRun(event.result,"TODO", videoView);
        }
    }
    private void OnChannelVideoListComplete(YoutubeChannelVideoListCompleteEvent result)
    {

    }
    private void OnVideoLiveChatComplete(YoutubeVideoLiveChatCompleteEvent event)
    {
        if (!this.videoModel.IsActiveRun())
            throw new IllegalStateException("Active run data interrupted or not stored properly:  YoutubeServiceRunner -> VideoMetadata");

        // -> Apply YoutubeLiveChat:  YoutubeChat
        if (event.result)
            this.youtubeEntityService.ApplyLiveChatResult(event.payload);

        // Failure!
        else
        {
            // Notify Listeners
            this.videoModel.CompleteRun(event.result,"TODO", null);
            return;
        }

        // -> Audio Download
        if (this.videoModel.GetActiveRunner().getIncludeMediaFile() &&
            this.videoModel.GetActiveRunner().getAudioOnly())
        {
            // Update Run Type: Audio (only) Media
            this.videoModel.SetActiveRequest(YoutubeDownloaderRunType.VideoAudioDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.videoModel.GetActiveRequest());
        }

        // -> Video Download
        else if (this.videoModel.GetActiveRunner().getIncludeMediaFile())
        {
            // Update Run Type: Audio (only) Media
            this.videoModel.SetActiveRequest(YoutubeDownloaderRunType.VideoDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.videoModel.GetActiveRequest());
        }

        // Complete Run: Success based on last shell runner
        else
        {
            var request = this.videoModel.GetActiveRequest();

            // Fetch Result
            var videoView = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

            // Notify Listeners
            this.videoModel.CompleteRun(event.result,"TODO", videoView);
        }
    }
    private void OnAudioDownloadComplete(YoutubeAudioDownloadCompleteEvent event)
    {
        if (!this.videoModel.IsActiveRun())
            throw new IllegalStateException("Active run data interrupted or not stored properly:  YoutubeServiceRunner -> VideoMetadata");

        var request = this.videoModel.GetActiveRequest();

        // -> Apply Media Download:  YoutubeVideoExtension (plus tracking data for YoutubeVideo)
        if (event.result)
            this.youtubeEntityService.ApplyMediaDownloadResult(request.getVideoId(), event.payload, true);      // Audio Media

        // Failure!
        else
        {
            // Notify Listeners
            this.videoModel.CompleteRun(event.result,"TODO", null);
            return;
        }

        // Fetch Result!
        var videoView = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

        // Success!  (notifies listeners)
        this.videoModel.CompleteRun(event.result,"TODO", videoView);
    }
    private void OnVideoDownloadComplete(YoutubeVideoDownloadCompleteEvent event)
    {
        if (!this.videoModel.IsActiveRun())
            throw new IllegalStateException("Active run data interrupted or not stored properly:  YoutubeServiceRunner -> VideoMetadata");

        var request = this.videoModel.GetActiveRequest();

        // -> Apply Media Download:  YoutubeVideoExtension (plus tracking data for YoutubeVideo)
        if (event.result)
            this.youtubeEntityService.ApplyMediaDownloadResult(request.getVideoId(), event.payload, false);     // Video Media

        // Failure!
        else
        {
            // Notify Listeners
            this.videoModel.CompleteRun(event.result,"TODO", null);
            return;
        }

        // Fetch Result!
        var videoView = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

        // Success!  (notifies listeners)
        this.videoModel.CompleteRun(event.result,"TODO", videoView);
    }

    @Override
    public String AddListener_Video(Consumer<ServiceRunnerResult<VideoView>> listener)
    {
        return this.videoModel.AddListener(listener);
    }
    @Override
    public String AddListener_Channel(Consumer<ServiceRunnerResult<ChannelView>> listener)
    {
        return this.channelModel.AddListener(listener);
    }
    @Override
    public void RemoveListener_Video(String listenerToken)
    {
        this.videoModel.RemoveListener(listenerToken);
    }
    @Override
    public void RemoveListener_Channel(String listenerToken)
    {
        this.channelModel.RemoveListener(listenerToken);
    }
    @Override
    public void RunAsync_Video(ServiceRunner model, String videoId) throws IllegalArgumentException
    {
        var serviceRunnerType = this.youtubeEntityService.GetEntity(ServiceRunnerType.class, model.getServiceRunnerTypeId());

        if (serviceRunnerType == null)
            throw new IllegalArgumentException("ServiceRunnerType not found:  " +  model.getServiceRunnerTypeId());

        // Video Metadata
        var request = YoutubeDownloaderRequest.FromServiceRunner(model, YoutubeDownloaderRunType.VideoMetadata, YoutubeDownloaderBrowserType.Firefox);

        // Initialize Run
        this.videoModel.InitializeRun(model, request);

        // -> Execute (async)
        this.youtubeDownloaderService.ExecuteRequestAsync(request);
    }

    @Override
    public void RunAsync_Channel(ServiceRunner model, String channelId)
    {
    }
}
