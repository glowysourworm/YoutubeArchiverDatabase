package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerChannel;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;

public interface IYoutubeServiceRunner
{
    ServiceRunnerResult<ChannelView> RunChannel(ServiceRunnerChannel model);
    ServiceRunnerResult<VideoView> RunVideo(ServiceRunnerVideo model);
}
