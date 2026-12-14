package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerLog;

public class ServiceRunnerResult<T>
{
    public final ServiceRunner serviceRunner;
    public final ServiceRunnerLog serviceRunnerLog;
    public final T payload;
    public final boolean result;

    public ServiceRunnerResult(ServiceRunner serviceRunner, ServiceRunnerLog serviceRunnerLog, boolean result, T payload)
    {
        this.serviceRunner = serviceRunner;
        this.serviceRunnerLog = serviceRunnerLog;
        this.result = result;
        this.payload = payload;
    }
}
