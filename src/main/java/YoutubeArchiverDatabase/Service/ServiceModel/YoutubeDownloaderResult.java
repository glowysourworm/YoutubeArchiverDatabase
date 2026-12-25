package YoutubeArchiverDatabase.Service.ServiceModel;

public abstract class YoutubeDownloaderResult
{
    protected final Object payload;
    protected final boolean result;

    protected YoutubeDownloaderResult(Object payload, boolean result)
    {
        this.payload = payload;
        this.result = result;
    }

    public boolean GetResult()
    {
        return this.result;
    }
}
