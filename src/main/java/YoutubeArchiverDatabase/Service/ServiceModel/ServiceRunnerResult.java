package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;

public class ServiceRunnerResult<T>
{
    public final T payload;
    public final boolean result;
    public final String resultMessage;

    public ServiceRunnerResult(boolean result, String resultMessage, T payload)
    {
        this.result = result;
        this.resultMessage = resultMessage;
        this.payload = payload;
    }
}
