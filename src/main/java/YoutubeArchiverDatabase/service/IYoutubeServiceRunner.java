package YoutubeArchiverDatabase.service;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.service.model.ServiceRunnerResult;

public interface IYoutubeServiceRunner
{
    ServiceRunnerResult<ChannelView> RunChannel(ServiceRunnerChannel model);
    ServiceRunnerResult<VideoView> RunVideo(ServiceRunnerVideo model);
}
