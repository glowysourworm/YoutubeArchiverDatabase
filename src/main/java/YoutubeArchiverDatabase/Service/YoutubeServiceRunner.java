package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerModel;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.function.Consumer;

/// Application service that corresponds to the ServiceRunner entity in the
/// database. Each type of "service runner" is enumerated in the ServiceRunnerTypes
/// enumeration. This service is meant to complete all necessary steps in the run;
/// document the results; store them in the database; and notify the user that the
/// run is complete.
public class YoutubeServiceRunner implements IYoutubeServiceRunner
{
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final YoutubeEntityService youtubeEntityService;

    private ServiceRunnerModel videoModel;
    private ServiceRunnerModel channelModel;
    private ServiceRunnerModel channelVideoModel;                       // Current model of the queue
    private Queue<ServiceRunnerModel> channelVideoModelQueue;

    // Performs Service Runner Operations
    private YoutubeServiceRunnerSequence activeSequence;

    // Listeners
    private final List<Consumer<ServiceRunnerResult<VideoView>>> videoListeners;
    private final List<Consumer<ServiceRunnerResult<ChannelView>>> channelListeners;
    private final List<Consumer<String>> errorListeners;

    public YoutubeServiceRunner(YoutubeArchiverConfiguration configuration, YoutubeDownloaderService youtubeDownloaderService, YoutubeEntityService youtubeEntityService)
    {
        this.configuration = configuration;
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeEntityService = youtubeEntityService;

        this.videoModel = null;
        this.channelModel = null;
        this.channelVideoModel = null;
        this.channelVideoModelQueue = new LinkedList<>();

        this.videoListeners = new ArrayList<>();
        this.channelListeners = new ArrayList<>();
        this.errorListeners = new ArrayList<>();

        // This gets reset to a new instance for reach run
        this.activeSequence = null;
    }

    @Override
    public void AddListener_Video(Consumer<ServiceRunnerResult<VideoView>> listener)
    {
        this.videoListeners.add(listener);
    }
    @Override
    public void AddListener_Channel(Consumer<ServiceRunnerResult<ChannelView>> listener)
    {
        this.channelListeners.add(listener);
    }
    @Override
    public void RemoveListener_Video(Consumer<ServiceRunnerResult<VideoView>> listener)
    {
        this.videoListeners.remove(listener);
    }
    @Override
    public void RemoveListener_Channel(Consumer<ServiceRunnerResult<ChannelView>> listener)
    {
        this.channelListeners.remove(listener);
    }
    @Override
    public void RunAsync_Video(ServiceRunner model, String videoId) throws IllegalArgumentException
    {
        if (this.activeSequence != null)
            throw new IllegalStateException("Active run in progress. Please wait until it is complete");

        this.videoModel = CreateRunner(model,YoutubeDownloaderRunType.VideoMetadata, YoutubeDownloaderBrowserType.Firefox);

        if (this.videoModel == null)
            throw new IllegalArgumentException("ServiceRunnerType not found:  " +  model.getServiceRunnerTypeId());

        var request = YoutubeDownloaderRequest.FromServiceRunner(model, YoutubeDownloaderRunType.VideoMetadata, YoutubeDownloaderBrowserType.Firefox);

        // Start Run (Hook, Execute)
        this.activeSequence = new YoutubeServiceRunnerSequence(youtubeDownloaderService, youtubeEntityService, model, request);
        this.activeSequence.AddListener(this::OnVideoSequenceComplete);
        this.activeSequence.Execute();
    }

    @Override
    public void RunAsync_Channel(ServiceRunner model, String channelId)
    {
        // Channel Service Runner:
        //
        // 0) Verify Service Runner; Insert if built from default
        // 1) Downloads Video List
        // 2) Executes Video Service Runner(s)

        this.channelModel = CreateRunner(model, YoutubeDownloaderRunType.ChannelVideoList, YoutubeDownloaderBrowserType.Firefox);

        if (this.channelModel == null)
            throw new IllegalArgumentException("ServiceRunnerType not found:  " +  model.getServiceRunnerTypeId());

        var request = YoutubeDownloaderRequest.FromServiceRunner(model, YoutubeDownloaderRunType.ChannelVideoList, YoutubeDownloaderBrowserType.Firefox);

        // Start Run (Hook, Execute)
        this.activeSequence = new YoutubeServiceRunnerSequence(youtubeDownloaderService, youtubeEntityService, model, request);
        this.activeSequence.AddListener(this::OnChannelSequenceComplete);
        this.activeSequence.Execute();
    }

    // Video Sequence
    private void OnVideoSequenceComplete(YoutubeServiceRunnerSequence activeSequence)
    {
        // Validate
        if (this.activeSequence == null ||
            this.activeSequence != activeSequence)
            throw new IllegalStateException("(Out of sync) Active run in progress. Please wait until it is complete.");

        // Unhook
        this.activeSequence.RemoveListener(this::OnVideoSequenceComplete);

        // Validate (Video / Channel)
        if (this.channelModel != null || this.videoModel == null || this.channelVideoModel != null)
             throw new IllegalStateException("(Out of sync) Active run invalid.");

        // Video
        var result = this.activeSequence.GetResult();
        var resultMessage = this.activeSequence.GetResultMessage();
        var videoResult = this.activeSequence.GetVideoResult();

        // -> ServiceRunner, ServiceRunnerLog
        var resultLog = SetServiceRunnerComplete(this.videoModel, result, resultMessage);

        // Notify
        Notify(this.videoModel.GetRunner(), resultLog, result, videoResult);

        // End Sequence
        DisposeSequence(true);
    }

    private void OnChannelSequenceComplete(YoutubeServiceRunnerSequence activeSequence)
    {
        // Validate
        if (this.activeSequence == null ||
            this.activeSequence != activeSequence)
            throw new IllegalStateException("(Out of sync) Active run in progress. Please wait until it is complete.");

        // Unhook
        this.activeSequence.RemoveListener(this::OnChannelSequenceComplete);

        // Validate (Video / Channel)
        if (this.channelModel == null || this.videoModel != null || this.channelVideoModel != null)
            throw new IllegalStateException("(Out of sync) Active run invalid.");

        // Channel:  Re-queue the videos using the default runner
        var result = this.activeSequence.GetResult();
        var resultMessage = this.activeSequence.GetResultMessage();
        var videoList = this.activeSequence.GetChannelVideoListResult();

        // Error:  Channel Data Fetch error has to be reported (terminate run)
        //
        if (!result)
        {
            // End Sequence
            DisposeSequence(true);
            NotifyError("Error completing service runner run. Channel video list failed.");
        }

        // Procedure:  This all has to be run on the same channel runner. Each video
        //             sequence result may be kept separately and received on a third
        //             method to terminate the channel runner - once they all have been
        //             accounted for.
        //
        else
        {
            for (var videoId : videoList)
            {
                // Check for ServiceRunner
                var serviceRunner = this.youtubeEntityService.GetServiceRunner(videoId);
                var isDefault = serviceRunner == null;

                // Default Runner:  Clone and set targetId
                if (isDefault)
                {
                    serviceRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultVideoRunner, videoId);

                    // Persist Runner
                    this.youtubeEntityService.AddUpdateEntity(serviceRunner);
                }

                // Create Run Model
                var nextModel = CreateRunner(serviceRunner, YoutubeDownloaderRunType.VideoMetadata, YoutubeDownloaderBrowserType.Firefox);

                if (this.channelVideoModel == null)
                    throw new IllegalArgumentException("ServiceRunnerType not found:  " +  serviceRunner.getServiceRunnerTypeId());

                // Queue Video Model(s)
                this.channelVideoModelQueue.add(nextModel);
            }

            // -> Process Next Channel Video
            if (!this.channelVideoModelQueue.isEmpty())
            {
                // End Sequence
                DisposeSequence(false);

                // Start Next Sequence (channel video)
                this.channelVideoModel = this.channelVideoModelQueue.remove();

                // Start Run (Hook, Execute)
                this.activeSequence = new YoutubeServiceRunnerSequence(youtubeDownloaderService,
                                                                       youtubeEntityService,
                                                                       this.channelVideoModel.GetRunner(),
                                                                       this.channelVideoModel.GetRequest());

                this.activeSequence.AddListener(this::OnChannelVideoSequenceComplete);
                this.activeSequence.Execute();
            }

            // Success! (there were no videos in the list)
            else
            {
                // -> ServiceRunner, ServiceRunnerLog
                var runnerLog = SetServiceRunnerComplete(this.channelModel, result, resultMessage);

                // -> Notify
                Notify(this.channelModel.GetRunner(), runnerLog, result, this.activeSequence.GetChannelResult());

                // End Sequence
                DisposeSequence(true);
            }
        }
    }

    private void OnChannelVideoSequenceComplete(YoutubeServiceRunnerSequence activeSequence)
    {
        // Validate
        if (this.activeSequence == null ||
            this.activeSequence != activeSequence)
            throw new IllegalStateException("(Out of sync) Active run in progress. Please wait until it is complete.");

        // Unhook
        this.activeSequence.RemoveListener(this::OnChannelVideoSequenceComplete);

        // Validate (Video / Channel)
        if (this.channelModel == null || this.videoModel != null || this.channelVideoModel == null)
            throw new IllegalStateException("(Out of sync) Active run invalid.");

        // Channel Video Model:  Queue the next video until they're complete. Then
        //                       the Channel Model must be completed also.
        var result = this.activeSequence.GetResult();
        var resultMessage = this.activeSequence.GetResultMessage();
        var runComplete = this.channelVideoModelQueue.isEmpty();

        // First, take care of the Channel Video runner. Then, decide whether or
        // not to continue based on what work is left in the queue. If it is complete,
        // then complete the Channel runner.

        // Success!
        if (result)
        {
            // Complete ServiceRunner (log result) (video only)
            var runnerLog = this.SetServiceRunnerComplete(this.channelVideoModel, result, resultMessage);

            // Nothing to report (sequence still in progress) (individual videos are not notified)
        }
        // Failure!
        else
        {
            // End Sequence
            DisposeSequence(true);
            NotifyError("Error completing service runner run. Channel video runner failed.");
            return;
        }

        if (!runComplete)
        {
            // End Sequence (video)
            DisposeSequence(false);

            // Start Next Sequence (channel video)
            this.channelVideoModel = this.channelVideoModelQueue.remove();

            // Start Run (Hook, Execute)
            this.activeSequence = new YoutubeServiceRunnerSequence(youtubeDownloaderService,
                                                                   youtubeEntityService,
                                                                   this.channelVideoModel.GetRunner(),
                                                                   this.channelVideoModel.GetRequest());

            this.activeSequence.AddListener(this::OnChannelVideoSequenceComplete);
            this.activeSequence.Execute();
        }

        // Channel Runner Complete!
        else
        {
            // Complete ServiceRunner (log result) (video only)
            var runnerLog = this.SetServiceRunnerComplete(this.channelModel, result, resultMessage);

            // -> Notify
            Notify(this.channelModel.GetRunner(), runnerLog, result, this.activeSequence.GetChannelResult());

            // End Sequence
            DisposeSequence(true);
        }
    }

    private ServiceRunnerModel CreateRunner(ServiceRunner model, YoutubeDownloaderRunType runType, YoutubeDownloaderBrowserType browserType)
    {
        var serviceRunnerType = this.youtubeEntityService.GetEntity(ServiceRunnerType.class, model.getServiceRunnerTypeId());

        if (serviceRunnerType == null)
            return null;

        // Create Request
        var request = YoutubeDownloaderRequest.FromServiceRunner(model, runType, browserType);

        return new ServiceRunnerModel(model, request, Instant.now());
    }

    private void NotifyError(String message)
    {
        for (var listener : this.errorListeners)
        {
            listener.accept(message);
        }
    }

    private void Notify(ServiceRunner serviceRunner, ServiceRunnerLog serviceRunnerLog, boolean runResult, VideoView payload)
    {
        var result = new ServiceRunnerResult<VideoView>(serviceRunner, serviceRunnerLog, runResult, payload);

        // -> Notify Listener Code
        for (var listener : this.videoListeners)
        {
            listener.accept(result);
        }
    }
    private void Notify(ServiceRunner serviceRunner, ServiceRunnerLog serviceRunnerLog, boolean runResult, ChannelView payload)
    {
        var result = new ServiceRunnerResult<ChannelView>(serviceRunner, serviceRunnerLog, runResult, payload);

        // -> Notify Listener Code
        for (var listener : this.channelListeners)
        {
            listener.accept(result);
        }
    }

    private void DisposeSequence(boolean channelSequenceComplete)
    {
        this.activeSequence = null;
        this.videoModel = null;
        this.channelVideoModel = null;

        if (channelSequenceComplete)
        {
            this.channelModel = null;
            this.channelVideoModelQueue.clear();
        }
    }

    // Updates ServiceRunner (database) entities
    private ServiceRunnerLog SetServiceRunnerComplete(ServiceRunnerModel activeRunner, boolean result, String resultMessage)
    {
        // Calculate Run Time
        var deltaSeconds = activeRunner.CompleteRun(result, resultMessage);

        // Service Runner:  Update Database!
        var serviceRunnerLog = new ServiceRunnerLog();

        // Service Runner Log:  Add!
        serviceRunnerLog.setServiceRunnerId(activeRunner.GetRunner().getTrackedEntityId());

        serviceRunnerLog.setResult(result);
        serviceRunnerLog.setResultMessage(resultMessage);
        serviceRunnerLog.setServiceCompletedTime(Instant.now());
        serviceRunnerLog.setServiceRunTime(Instant.ofEpochSecond(deltaSeconds));

        // -> Add / Update
        this.youtubeEntityService.AddUpdateEntity(activeRunner.GetRunner());
        this.youtubeEntityService.AddUpdateEntity(serviceRunnerLog);

        return serviceRunnerLog;
    }
}
