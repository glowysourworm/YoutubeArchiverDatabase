package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerType;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeVideoMetadataCompleteEvent;
import YoutubeArchiverDatabase.Model.ServiceModel.ServiceRunnerModel;
import YoutubeArchiverDatabase.Model.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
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
    private final ServiceRunnerModel<YoutubeVideoMetadata> videoMetadataModel;

    public YoutubeServiceRunner(YoutubeDownloaderService youtubeDownloaderService, YoutubeEntityService youtubeEntityService)
    {
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeEntityService = youtubeEntityService;

        this.videoMetadataModel = new ServiceRunnerModel<>(youtubeEntityService);                           // Performs Database Operations!
        this.youtubeDownloaderService.AddListener_VideoMetadataComplete(this::OnVideoMetadataComplete);
    }

    // -> Video Metadata: Complete
    private void OnVideoMetadataComplete(YoutubeVideoMetadataCompleteEvent event)
    {
        if (!this.videoMetadataModel.IsActiveRun())
            throw new IllegalStateException("Active run data interrupted or not stored properly:  YoutubeServiceRunner -> VideoMetadata");

        // -> Database Update (service runner entities) -> Notify Listeners
        this.videoMetadataModel.CompleteRun(event.result, "TODO", event.payload);
    }

    @Override
    public String AddListener_VideoMetadata(Consumer<ServiceRunnerResult<YoutubeVideoMetadata>> listener)
    {
        return this.videoMetadataModel.AddListener(listener);
    }
    @Override
    public void RemoveListener_VideoMetadata(String listenerToken)
    {
        this.videoMetadataModel.RemoveListener(listenerToken);
    }
    @Override
    public void RunAsync_Video(ServiceRunner model, String videoId) throws IllegalArgumentException
    {
        var serviceRunnerType = this.youtubeEntityService.GetEntity(ServiceRunnerType.class, model.getServiceRunnerTypeId());

        if (serviceRunnerType == null)
            throw new IllegalArgumentException("ServiceRunnerType not found:  " +  model.getServiceRunnerTypeId());

        // Video Metadata
        var request = new YoutubeDownloaderRequest();
        request.videoId = videoId;
        request.runType = YoutubeDownloaderRunType.VideoMetadata;

        // Initialize Run
        this.videoMetadataModel.InitializeRun(model);

        // -> Execute (async)
        this.youtubeDownloaderService.ExecuteRequestAsync(request);
    }

    @Override
    public void RunAsync_Channel(ServiceRunner model, String channelId)
    {
    }
}
