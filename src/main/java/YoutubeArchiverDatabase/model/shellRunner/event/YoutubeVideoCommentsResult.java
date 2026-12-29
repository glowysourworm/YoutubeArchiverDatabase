package YoutubeArchiverDatabase.model.shellRunner.event;

import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.Comment;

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
