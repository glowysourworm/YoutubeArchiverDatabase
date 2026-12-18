package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Service.EventModel.*;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Subtitles;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.ServiceRunner.*;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class YoutubeDownloaderService implements IYoutubeArchiverInitializer
{
    // Application Configuration
    private YoutubeArchiverConfiguration configuration;

    private final List<Consumer<YoutubeAudioDownloadCompleteEvent>> audioDownloadListeners;
    private final List<Consumer<YoutubeChannelVideoListCompleteEvent>> channelVideoListListeners;
    private final List<Consumer<YoutubeChannelIdCompleteEvent>> channelIdListeners;
    private final List<Consumer<YoutubeVideoCommentsCompleteEvent>> videoCommentsListeners;
    private final List<Consumer<YoutubeVideoDescriptionCompleteEvent>> videoDescriptionListeners;
    private final List<Consumer<YoutubeVideoDownloadCompleteEvent>> videoDownloadListeners;
    private final List<Consumer<YoutubeVideoLiveChatCompleteEvent>> videoLiveChatListeners;
    private final List<Consumer<YoutubeVideoMetadataCompleteEvent>> videoMetadataListeners;
    private final List<Consumer<YoutubeVideoSubtitlesCompleteEvent>> videoSubtitlesListeners;

    // Execution Queue
    private Queue<YoutubeDownloaderRequest> requestQueue;

    // Async Blocking
    private final boolean working;
    private final int workLimit;
    private final AtomicInteger workCount;

    public YoutubeDownloaderService()
    {
        this.audioDownloadListeners = new ArrayList<>();
        this.channelVideoListListeners = new ArrayList<>();
        this.channelIdListeners = new ArrayList<>();
        this.videoCommentsListeners = new ArrayList<>();
        this.videoDescriptionListeners = new ArrayList<>();
        this.videoDownloadListeners = new ArrayList<>();
        this.videoLiveChatListeners = new ArrayList<>();
        this.videoMetadataListeners = new ArrayList<>();
        this.videoSubtitlesListeners = new ArrayList<>();

        this.requestQueue = new ArrayDeque<>();
        this.working = false;
        this.workLimit = 1;
        this.workCount = new AtomicInteger(0);
    }

    public void Initialize(YoutubeArchiverConfiguration configuration)
    {
        if (IsInitialized())
            throw new IllegalStateException("Service Already Initialized");

        this.configuration = configuration;
    }

    public boolean IsInitialized()
    {
        return this.configuration != null;
    }

    private void OnYoutubeAudioDownloadComplete(Path audioFilePath)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.audioDownloadListeners)
        {
            listener.accept(new YoutubeAudioDownloadCompleteEvent(audioFilePath, audioFilePath != null));
        }

        CheckWork();
    }
    private void OnYoutubeChannelVideoListComplete(List<String> videoIds)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.channelVideoListListeners)
        {
            listener.accept(new YoutubeChannelVideoListCompleteEvent(videoIds, videoIds != null));
        }

        CheckWork();
    }
    private void OnYoutubeChannelIdComplete(String channelId)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.channelIdListeners)
        {
            listener.accept(new YoutubeChannelIdCompleteEvent(channelId, channelId != null));
        }

        CheckWork();
    }
    private void OnYoutubeVideoCommentsComplete(List<Comment> comments)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.videoCommentsListeners)
        {
            listener.accept(new YoutubeVideoCommentsCompleteEvent(comments, comments != null));
        }

        CheckWork();
    }
    private void OnYoutubeVideoLiveChatComplete(YoutubeLiveChat youtubeLiveChat)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.videoLiveChatListeners)
        {
            listener.accept(new YoutubeVideoLiveChatCompleteEvent(youtubeLiveChat, true));
        }

        CheckWork();
    }
    private void OnYoutubeVideoDescriptionComplete(String description)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.videoDescriptionListeners)
        {
            listener.accept(new YoutubeVideoDescriptionCompleteEvent(description, description != null));
        }

        CheckWork();
    }
    private void OnYoutubeVideoDownloadComplete(Path videoFilePath)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.videoDownloadListeners)
        {
            listener.accept(new YoutubeVideoDownloadCompleteEvent(videoFilePath, videoFilePath != null));
        }

        CheckWork();
    }
    private void OnYoutubeVideoMetadataComplete(YoutubeVideoMetadata metadata)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.videoMetadataListeners)
        {
            listener.accept(new YoutubeVideoMetadataCompleteEvent(metadata, metadata != null));
        }

        CheckWork();
    }
    private void OnYoutubeVideoSubtitlesComplete(List<Subtitles> subtitles)
    {
        // Work Count
        this.workCount.decrementAndGet();

        // -> Publish Response (request (saved), payload, success / failure)
        for (var listener : this.videoSubtitlesListeners)
        {
            listener.accept(new YoutubeVideoSubtitlesCompleteEvent(subtitles, subtitles != null));
        }

        CheckWork();
    }

    public void ExecuteRequest(YoutubeDownloaderRequest request)
    {
        if (!this.IsInitialized())
            throw new IllegalStateException("Service Not Initialized");

        // Working...
        if (this.working || !this.requestQueue.isEmpty())
            throw new IllegalStateException("Request queue is non-empty. The service is running async operations!");

        ExecuteRequestImpl(request);
    }

    public void ExecuteRequestAsync(YoutubeDownloaderRequest request)
    {
        if (!this.IsInitialized())
            throw new IllegalStateException("Service Not Initialized");

        // Enqueue
        this.requestQueue.add(request);

        CheckWork();
    }

    private void CheckWork()
    {
        // Main Thread (here)

        if (!this.requestQueue.isEmpty() &&
            !this.working &&
             this.workCount.get() < this.workLimit)
        {
            // Work Count
            this.workCount.incrementAndGet();

            // Dequeue
            var workItem = this.requestQueue.poll();

            // -> Async
            ExecuteRequestAsyncImpl(workItem);
        }
    }

    private void ExecuteRequestAsyncImpl(YoutubeDownloaderRequest request)
    {
        // Run our execution method asynchronously
        var asyncRunner = new CompletableFuture<Void>();

        asyncRunner.completeAsync(() ->
        {
            // -> Event Listeners (-> CheckWork())
            this.ExecuteRequestImpl(request);
            return null;
        });
    }


    private void ExecuteRequestImpl(YoutubeDownloaderRequest request)
    {
        // IServiceRunner -> Notify()
        //
        // The result is handled in the listener code. The EventAggregator forwards the
        // result onward (once the runners have completed)
        //

        try
        {
            switch (request.getRunType())
            {
                case YoutubeDownloaderRunType.VideoMetadata:
                {
                    var runner = new YoutubeVideoMetadataRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeVideoMetadataComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeVideoMetadataComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoComments:
                {
                    var runner = new YoutubeVideoCommentsRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeVideoCommentsComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeVideoCommentsComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoLiveChat:
                {
                    var runner = new YoutubeVideoLiveChatRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeVideoLiveChatComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeVideoLiveChatComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoDescription:
                {
                    var runner = new YoutubeVideoDescriptionRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeVideoDescriptionComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeVideoDescriptionComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoSubtitleList:
                {
                    var runner = new YoutubeVideoSubtitlesRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeVideoSubtitlesComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeVideoSubtitlesComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoDownload:
                {
                    var runner = new YoutubeVideoDownloadRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeVideoDownloadComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeVideoDownloadComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.VideoAudioDownload:
                {
                    var runner = new YoutubeAudioDownloadRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeAudioDownloadComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeAudioDownloadComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.ChannelVideoList:
                {
                    var runner = new YoutubeChannelVideoListRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeChannelVideoListComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeChannelVideoListComplete);
                    runner = null;
                }
                break;
                case YoutubeDownloaderRunType.ChannelId:
                {
                    var runner = new YoutubeChannelIdRunner(this.configuration);
                    runner.AddListener(this::OnYoutubeChannelIdComplete);
                    runner.Initialize(request);
                    runner.Execute();
                    runner.RemoveListener(this::OnYoutubeChannelIdComplete);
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
    }

    public void AddListener_AudioDownloadComplete(Consumer<YoutubeAudioDownloadCompleteEvent> listener)
    {
        this.audioDownloadListeners.add(listener);
    }
    public void RemoveListener_AudioDownloadComplete(Consumer<YoutubeAudioDownloadCompleteEvent> listener)
    {
        this.audioDownloadListeners.remove(listener);
    }
    public void AddListener_ChannelVideoListComplete(Consumer<YoutubeChannelVideoListCompleteEvent> listener)
    {
        this.channelVideoListListeners.add(listener);
    }
    public void RemoveListener_ChannelVideoListComplete(Consumer<YoutubeChannelVideoListCompleteEvent> listener)
    {
        this.channelVideoListListeners.remove(listener);
    }
    public void AddListener_ChannelIdComplete(Consumer<YoutubeChannelIdCompleteEvent> listener)
    {
        this.channelIdListeners.add(listener);
    }
    public void RemoveListener_ChannelIdComplete(Consumer<YoutubeChannelIdCompleteEvent> listener)
    {
        this.channelIdListeners.remove(listener);
    }
    public void AddListener_VideoCommentsComplete(Consumer<YoutubeVideoCommentsCompleteEvent> listener)
    {
        this.videoCommentsListeners.add(listener);
    }
    public void RemoveListener_VideoCommentsComplete(Consumer<YoutubeVideoCommentsCompleteEvent> listener)
    {
        this.videoCommentsListeners.remove(listener);
    }
    public void AddListener_VideoDescriptionComplete(Consumer<YoutubeVideoDescriptionCompleteEvent> listener)
    {
        this.videoDescriptionListeners.add(listener);
    }
    public void RemoveListener_VideoDescriptionComplete(Consumer<YoutubeVideoDescriptionCompleteEvent> listener)
    {
        this.videoDescriptionListeners.remove(listener);
    }
    public void AddListener_VideoDownloadComplete(Consumer<YoutubeVideoDownloadCompleteEvent> listener)
    {
        this.videoDownloadListeners.add(listener);
    }
    public void RemoveListener_VideoDownloadComplete(Consumer<YoutubeVideoDownloadCompleteEvent> listener)
    {
        this.videoDownloadListeners.remove(listener);
    }
    public void AddListener_VideoLiveChatComplete(Consumer<YoutubeVideoLiveChatCompleteEvent> listener)
    {
        this.videoLiveChatListeners.add(listener);
    }
    public void RemoveListener_VideoLiveChatComplete(Consumer<YoutubeVideoLiveChatCompleteEvent> listener)
    {
        this.videoLiveChatListeners.remove(listener);
    }
    public void AddListener_VideoMetadataComplete(Consumer<YoutubeVideoMetadataCompleteEvent> listener)
    {
        this.videoMetadataListeners.add(listener);
    }
    public void RemoveListener_VideoMetadataComplete(Consumer<YoutubeVideoMetadataCompleteEvent> listener)
    {
        this.videoMetadataListeners.remove(listener);
    }
    public void AddListener_VideoSubtitlesComplete(Consumer<YoutubeVideoSubtitlesCompleteEvent> listener)
    {
        this.videoSubtitlesListeners.add(listener);
    }
    public void RemoveListener_VideoSubtitlesComplete(Consumer<YoutubeVideoSubtitlesCompleteEvent> listener)
    {
        this.videoSubtitlesListeners.remove(listener);
    }
}
