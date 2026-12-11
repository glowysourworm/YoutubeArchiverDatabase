package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;

import java.util.List;

public class YoutubeVideoCommentsCompleteEvent extends YoutubeDownloaderResponse<List<Comment>>
{
    public YoutubeVideoCommentsCompleteEvent(List<Comment> payload, boolean result)
    {
        super(payload, result);
    }
}
