package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Service.EventModel.*;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class YoutubeServiceRunnerSequence
{
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final YoutubeEntityService youtubeEntityService;
    private final ServiceRunner serviceRunner;

    private final List<Consumer<YoutubeServiceRunnerSequence>> listeners;

    private boolean result;
    private String resultMessage;
    private YoutubeDownloaderRequest request;
    private VideoView videoResult;
    private ChannelView channelResult;
    private List<String> channelVideoListResult;

    public YoutubeServiceRunnerSequence(YoutubeDownloaderService youtubeDownloaderService,
                                        YoutubeEntityService youtubeEntityService,
                                        ServiceRunner serviceRunner,
                                        YoutubeDownloaderRequest request)
    {
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeEntityService = youtubeEntityService;
        this.serviceRunner = serviceRunner;

        this.listeners = new ArrayList<>();

        // Workflows:
        //
        // Video:   Metadata -> (?) Live Chat(s) -> (?) Video / Audio -> (complete)
        // Channel: Video List -> (complete)
        //
        this.youtubeDownloaderService.AddListener_VideoMetadataComplete(this::OnVideoMetadataComplete);
        this.youtubeDownloaderService.AddListener_VideoDownloadComplete(this::OnVideoDownloadComplete);
        this.youtubeDownloaderService.AddListener_AudioDownloadComplete(this::OnAudioDownloadComplete);
        this.youtubeDownloaderService.AddListener_VideoLiveChatComplete(this::OnVideoLiveChatComplete);
        this.youtubeDownloaderService.AddListener_ChannelVideoListComplete(this::OnChannelVideoListComplete);

        this.request = request;
        this.result = true;
        this.channelVideoListResult = null;
        this.videoResult = null;
        this.channelResult = null;
    }

    public void Execute()
    {
        // -> Youtube Downloader Service (async)
        this.youtubeDownloaderService.ExecuteRequestAsync(this.request);
    }

    public void AddListener(Consumer<YoutubeServiceRunnerSequence> listener)
    {
        this.listeners.add(listener);
    }
    public void RemoveListener(Consumer<YoutubeServiceRunnerSequence> listener)
    {
        this.listeners.remove(listener);
    }
    public boolean GetResult()
    {
        return this.result;
    }
    public String GetResultMessage()
    {
        return "TODO";
    }
    public VideoView GetVideoResult()
    {
        return this.videoResult;
    }
    public ChannelView GetChannelResult()
    {
        return this.channelResult;
    }
    public List<String> GetChannelVideoListResult()
    {
        return this.channelVideoListResult;
    }

    private void Notify()
    {
        for (var listener : this.listeners)
        {
            listener.accept(this);
        }
    }

    // -> Video Metadata: Complete
    private void OnVideoMetadataComplete(YoutubeVideoMetadataCompleteEvent event)
    {
        // Update Result
        this.result &= event.result;

        // -> Apply YoutubeVideoMetadata:  YoutubeVideo, YoutubeVideoExtension, YoutubeComment
        if (event.result)
            this.youtubeEntityService.ApplyMetadataResult(event.payload);

        // Failure!
        else
        {
            Notify();
            return;
        }

        // -> Live Chat
        if ((event.payload.is_live ||
            event.payload.was_live) &&
            this.serviceRunner.getIncludeLiveChat())
        {
            // Update Run Type (video ID already set)
            this.request.setRunType(YoutubeDownloaderRunType.VideoLiveChat);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.request);
        }

        // -> Audio Download
        else if (this.serviceRunner.getIncludeMediaFile() &&
                this.serviceRunner.getAudioOnly())
        {
            // Update Run Type: Audio (only) Media
            this.request.setRunType(YoutubeDownloaderRunType.VideoAudioDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.request);
        }

        // -> Video Download
        else if (this.serviceRunner.getIncludeMediaFile())
        {
            // Update Run Type: Audio (only) Media
            this.request.setRunType(YoutubeDownloaderRunType.VideoDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.request);
        }

        // Complete Run: Success based on last shell runner
        else
        {
            // Fetch Result
            this.videoResult = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

            // Update Result
            this.result &= this.videoResult != null;

            Notify();
        }
    }

    // Channel Video List
    private void OnChannelVideoListComplete(YoutubeChannelVideoListCompleteEvent event)
    {
        // Update Result
        this.result &= event.result;

        // Success! Store Cannel Video ID Result
        if (event.result)
        {
            this.channelVideoListResult = event.payload;
            this.channelResult = this.youtubeEntityService.GetEntity(ChannelView.class, request.getChannelId());

            // -> Notify
            Notify();
        }

        // Failure!
        else
        {
            // -> Notify
            Notify();
        }
    }

    // Video Live Chat
    private void OnVideoLiveChatComplete(YoutubeVideoLiveChatCompleteEvent event)
    {
        // Update Result
        this.result &= event.result;

        // -> Apply YoutubeLiveChat:  YoutubeChat
        if (event.result)
            this.youtubeEntityService.ApplyLiveChatResult(event.payload);

        // Failure!
        else
        {
            Notify();
            return;
        }

        // -> Audio Download
        if (this.serviceRunner.getIncludeMediaFile() &&
            this.serviceRunner.getAudioOnly())
        {
            // Update Run Type: Audio (only) Media
            this.request.setRunType(YoutubeDownloaderRunType.VideoAudioDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.request);
        }

        // -> Video Download
        else if (this.serviceRunner.getIncludeMediaFile())
        {
            // Update Run Type: Audio (only) Media
            this.request.setRunType(YoutubeDownloaderRunType.VideoDownload);
            this.youtubeDownloaderService.ExecuteRequestAsync(this.request);
        }

        // Complete Run: Success based on last shell runner
        else
        {
            // Fetch Result
            this.videoResult = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

            // Update Result
            this.result &= this.videoResult != null;

            Notify();
        }
    }

    // Video (Audio) Download
    private void OnAudioDownloadComplete(YoutubeAudioDownloadCompleteEvent event)
    {
        // Update Result
        this.result &= event.result;

        // -> Apply Media Download:  YoutubeVideoExtension (plus tracking data for YoutubeVideo)
        if (event.result)
            this.youtubeEntityService.ApplyMediaDownloadResult(request.getVideoId(), event.payload, true);      // Audio Media

        // Failure!
        else
        {
            Notify();
            return;
        }

        // Fetch Result!
        this.videoResult = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

        // Update Result
        this.result &= this.videoResult != null;

        Notify();
    }

    // Video Download
    private void OnVideoDownloadComplete(YoutubeVideoDownloadCompleteEvent event)
    {
        // Update Result
        this.result &= event.result;

        // -> Apply Media Download:  YoutubeVideoExtension (plus tracking data for YoutubeVideo)
        if (event.result)
            this.youtubeEntityService.ApplyMediaDownloadResult(request.getVideoId(), event.payload, false);     // Video Media

        // Failure!
        else
        {
            Notify();
            return;
        }

        // Fetch Result!
        this.videoResult = this.youtubeEntityService.GetEntity(VideoView.class, request.getVideoId());

        // Update Result
        this.result &= this.videoResult != null;

        Notify();
    }
}
