package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;

import java.util.List;

public class YoutubeVideoCommentsResult extends YoutubeDownloaderResult
{
    public YoutubeVideoCommentsResult(List<Comment> comments)
    {
        super(comments, comments != null);
    }

    public List<Comment> GetComments()
    {
        return (List<Comment>)this.payload;
    }
}
