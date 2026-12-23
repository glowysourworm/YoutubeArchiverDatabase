package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerLog;

public class ServiceRunnerResult<T>
{
    public final ServiceRunnerVideo serviceRunner;
    public final ServiceRunnerLog serviceRunnerLog;
    public final T payload;
    public final boolean result;

    public ServiceRunnerResult(ServiceRunnerVideo serviceRunner, ServiceRunnerLog serviceRunnerLog, boolean result, T payload)
    {
        this.serviceRunner = serviceRunner;
        this.serviceRunnerLog = serviceRunnerLog;
        this.result = result;
        this.payload = payload;
    }
}
