package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.Model.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

import java.util.function.Consumer;

public interface IYoutubeServiceRunner
{
    String AddListener_VideoMetadata(Consumer<ServiceRunnerResult<YoutubeVideoMetadata>> listener);
    void RemoveListener_VideoMetadata(String listenerToken);

    void RunAsync_Channel(ServiceRunner model, String channelId);
    void RunAsync_Video(ServiceRunner model, String videoId);
}
