package YoutubeArchiverDatabase.Service.ServiceModel;

import java.util.List;

public class YoutubeChannelVideoListResult extends YoutubeDownloaderResult
{
    public YoutubeChannelVideoListResult(List<String> videoIds)
    {
        super(videoIds, videoIds != null);
    }

    public List<String> GetVideoIds()
    {
        return (List<String>)this.payload;
    }
}
