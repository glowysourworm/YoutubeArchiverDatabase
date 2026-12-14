package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;

import java.util.function.Consumer;

public interface IYoutubeServiceRunner
{
    String AddListener_Video(Consumer<ServiceRunnerResult<VideoView>> listener);
    String AddListener_Channel(Consumer<ServiceRunnerResult<ChannelView>> listener);

    void RemoveListener_Video(String listenerToken);
    void RemoveListener_Channel(String listenerToken);

    void RunAsync_Channel(ServiceRunner model, String channelId);
    void RunAsync_Video(ServiceRunner model, String videoId);
}
