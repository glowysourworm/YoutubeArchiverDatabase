package YoutubeArchiverDatabase.model.shellRunner.event;

public class YoutubeChannelIdResult extends YoutubeDownloaderResult
{
    public YoutubeChannelIdResult(String channelId)
    {
        super(channelId, channelId != null);
    }

    public String GetChannelId()
    {
        return (String)this.payload;
    }
}
