package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Model.ServiceRunner;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeVideoMetadataCompleteEvent;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerModel;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.MathHelpers;

import java.time.Instant;
import java.util.function.BiConsumer;

/// Application service that corresponds to the ServiceRunner entity in the
/// database. Each type of "service runner" is enumerated in the ServiceRunnerTypes
/// enumeration. This service is meant to complete all necessary steps in the run;
/// document the results; store them in the database; and notify the user that the
/// run is complete.
public class YoutubeServiceRunner implements IYoutubeServiceRunner
{
    private final YoutubeDownloaderService youtubeDownloaderService;

    // Video Metadata:  User Listeners
    private final ServiceRunnerModel<YoutubeVideoMetadata> videoMetadataModel;

    public YoutubeServiceRunner(YoutubeDownloaderService youtubeDownloaderService)
    {
        this.youtubeDownloaderService = youtubeDownloaderService;

        this.videoMetadataModel = new ServiceRunnerModel<>();
        this.youtubeDownloaderService.AddListener_VideoMetadataComplete(this::OnVideoMetadataComplete);
    }

    private void UpdateServiceRunner(ServiceRunner serviceRunner, Instant startTime)
    {
        var deltaSeconds = Instant.now().minusSeconds(startTime.getEpochSecond()).getEpochSecond();
        var attemptCount = serviceRunner.getAttemptCount() + 1;
        var currentAverage = serviceRunner.getAverageTimeSeconds();

        // Update Running Average
        serviceRunner.setAverageTimeSeconds(MathHelpers.CalculateRunningAverage(currentAverage, deltaSeconds, attemptCount));
        serviceRunner.setAttemptCount(attemptCount);
    }

    private void OnVideoMetadataComplete(YoutubeVideoMetadataCompleteEvent youtubeVideoMetadataCompleteEvent)
    {
        // Youtube Video Metadata:  Service Listeners
        for (var serviceRunner : this.videoMetadataModel.activeListeners.keySet())
        {
            var startTime = this.videoMetadataModel.startTimes.get(serviceRunner);
            var listener = this.videoMetadataModel.activeListeners.get(serviceRunner);

            if (youtubeVideoMetadataCompleteEvent.result)
                UpdateServiceRunner(serviceRunner, startTime);

            listener.accept(serviceRunner,youtubeVideoMetadataCompleteEvent.payload);
        }
    }

    @Override
    public void AddListener_VideoMetadata(BiConsumer<ServiceRunner, YoutubeVideoMetadata> listener)
    {
        this.videoMetadataModel.AddListener(listener);
    }
    @Override
    public void RemoveListener_VideoMetadata(BiConsumer<ServiceRunner, YoutubeVideoMetadata> listener)
    {
        this.videoMetadataModel.RemoveListener(listener);
    }
    @Override
    public void RunAsync_Video(ServiceRunner model, String videoId)
    {
        // TODO: Change these bit flags to follow the enum (or AN enum for other service runner composite types)

        // Video Metadata
        if (model.getVideoMetadata())
        {
            var request = new YoutubeDownloaderRequest();
            request.videoId = videoId;
            request.runType = YoutubeDownloaderRunType.VideoMetadata;

            this.youtubeDownloaderService.ExecuteRequestAsync(request);
        }
    }

    @Override
    public void RunAsync_Channel(ServiceRunner model, String channelId)
    {
    }
}
