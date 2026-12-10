package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Model.ServiceRunner;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

import java.util.function.BiConsumer;

public interface IYoutubeServiceRunner
{
    void AddListener_VideoMetadata(BiConsumer<ServiceRunner, YoutubeVideoMetadata> listener);
    void RemoveListener_VideoMetadata(BiConsumer<ServiceRunner, YoutubeVideoMetadata> listener);

    void RunAsync_Channel(ServiceRunner model, String channelId);
    void RunAsync_Video(ServiceRunner model, String videoId);
}
