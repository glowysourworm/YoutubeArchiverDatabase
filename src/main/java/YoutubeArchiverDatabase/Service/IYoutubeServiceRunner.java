package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;

import java.util.function.Consumer;

public interface IYoutubeServiceRunner
{
    void AddListener_Video(Consumer<ServiceRunnerResult<VideoView>> listener);
    void AddListener_Channel(Consumer<ServiceRunnerResult<ChannelView>> listener);

    void RemoveListener_Video(Consumer<ServiceRunnerResult<VideoView>> listener);
    void RemoveListener_Channel(Consumer<ServiceRunnerResult<ChannelView>> listener);

    void RunAsync_Channel(ServiceRunnerVideo model, String channelId);
    void RunAsync_Video(ServiceRunnerVideo model, String videoId);
}
