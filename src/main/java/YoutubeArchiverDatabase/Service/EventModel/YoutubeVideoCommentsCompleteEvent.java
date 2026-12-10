package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comments;

import java.util.List;

public class YoutubeVideoCommentsCompleteEvent extends YoutubeDownloaderResponse<List<Comments>>
{
    public YoutubeVideoCommentsCompleteEvent(List<Comments> payload, boolean result)
    {
        super(payload, result);
    }
}
