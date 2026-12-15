package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerLog;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.MathHelpers;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.UUID;
import java.util.function.Consumer;

/// Service Runner Model:  Manage many-to-one listeners-to-run. The ServiceRunner is managed one
/// at a time; and may be referenced by a string token.
/// @param <T>
public class ServiceRunnerModel<T>
{
    private final YoutubeEntityService youtubeEntityService;

    // Listeners (unique by string token)
    private HashMap<String, Consumer<ServiceRunnerResult<T>>> listeners;

    // Service Runner(s):  each pertains to a listener; but there may be multiple runners per listener
    private ServiceRunner activeRunner;
    private YoutubeDownloaderRequest activeRequest;
    private Instant activeStartTime;

    public ServiceRunnerModel(YoutubeEntityService youtubeEntityService)
    {
        // NOTE*** This hides database interaction from the primary component (YoutubeServiceRunner).
        //         Be aware that there may be multiple threads accessing multiple instances of this
        //         class!
        //
        //         The database connection should be thread-safe to the connection instance. So, this
        //         will be ok going forward so long as the callers / listeners are aware of how the
        //         control flow is handled.
        //
        this.youtubeEntityService = youtubeEntityService;

        this.listeners = new HashMap<>();
        this.activeRunner = null;
        this.activeStartTime = null;
        this.activeRequest = null;
    }

    /// Notifies listeners; provides run data; updates ServiceRunner (database); and sets model inactive to prepare for next run.
    public void CompleteRun(boolean result, String resultMessage, T runData)
    {
        if (this.activeRunner == null ||
            this.activeStartTime == null ||
            this.activeRequest == null)
            throw new IllegalStateException("Service run is already complete! Please initialize new run.");

        var deltaSeconds = Duration.between(this.activeStartTime, Instant.now()).getSeconds();
        var attemptCount = this.activeRunner.getAttemptCount() + 1;
        var currentAverage = this.activeRunner.getAverageTimeSeconds();

        // Update Running Average
        this.activeRunner.setAverageTimeSeconds(MathHelpers.CalculateRunningAverage(currentAverage, deltaSeconds, attemptCount));
        this.activeRunner.setAttemptCount(attemptCount);

        // Service Runner:  Update Database!
        var serviceRunnerLog = new ServiceRunnerLog();

        // Service Runner Log:  Add!
        serviceRunnerLog.setServiceRunnerId(this.activeRunner.getTrackedEntityId());

        serviceRunnerLog.setResult(result);
        serviceRunnerLog.setResultMessage(resultMessage);
        serviceRunnerLog.setServiceCompletedTime(Instant.now());
        serviceRunnerLog.setServiceRunTime(Instant.ofEpochSecond(deltaSeconds));

        // -> Add / Update
        this.youtubeEntityService.AddUpdateEntity(this.activeRunner);
        this.youtubeEntityService.AddUpdateEntity(serviceRunnerLog);

        for (var listener : this.listeners.values())
        {
            listener.accept(new ServiceRunnerResult<>(this.activeRunner, serviceRunnerLog, result, runData));
        }

        this.activeRunner = null;
        this.activeStartTime = null;
        this.activeRequest = null;
    }

    /// Returns true if there is a run active
    public boolean IsActiveRun()
    {
        return this.activeRunner != null;
    }

    /// Sets the request type to follow the service runner download workflow in YoutubeServiceRunner
    public void SetActiveRequest(YoutubeDownloaderRunType nextType)
    {
        // This will force the downloader to select the next shell runner
        // when executing the downloader service
        this.activeRequest.setRunType(nextType);
    }

    /// Returns active request
    public YoutubeDownloaderRequest GetActiveRequest()
    {
        return this.activeRequest;
    }

    public ServiceRunner GetActiveRunner()
    {
        return this.activeRunner;
    }

    /// Sets model for the next service runner
    public void InitializeRun(ServiceRunner serviceRunner, YoutubeDownloaderRequest request) throws IllegalStateException
    {
        if (this.activeRunner != null ||
            this.activeStartTime != null ||
            this.activeRequest != null)
            throw new IllegalStateException("Service run is still active! Please complete run before starting another.");

        this.activeRunner = serviceRunner;
        this.activeStartTime = Instant.now();
        this.activeRequest = request;
    }

    public String AddListener(Consumer<ServiceRunnerResult<T>> listener)
    {
        var token = UUID.randomUUID().toString();

        this.listeners.put(token, listener);

        return token;
    }
    public void RemoveListener(String listenerToken)
    {
        this.listeners.remove(listenerToken);
    }
}
