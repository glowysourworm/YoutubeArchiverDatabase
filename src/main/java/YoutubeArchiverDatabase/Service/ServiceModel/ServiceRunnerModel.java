package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Utility.MathHelpers;

import java.time.Duration;
import java.time.Instant;

/// Service Runner Model:  Houses the data for a run; takes the start and end times; and updates the
/// service runner statistics data.
public class ServiceRunnerModel
{
    // Service Runner(s):  each pertains to a listener; but there may be multiple runners per listener
    private final ServiceRunnerVideo activeRunner;
    private final YoutubeDownloaderRequest activeRequest;
    private final Instant activeStartTime;

    public ServiceRunnerModel(ServiceRunnerVideo activeRunner, YoutubeDownloaderRequest activeRequest, Instant activeStartTime)
    {
        this.activeRunner = activeRunner;
        this.activeStartTime = activeStartTime;
        this.activeRequest = activeRequest;
    }

    /// Updates Service Runner with run data
    /// @param result Success / Failure
    /// @param resultMessage Message from the downloader about the run
    /// @return Total delta seconds of the run
    public long CompleteRun(boolean result, String resultMessage)
    {
        if (this.activeRunner == null ||
            this.activeStartTime == null ||
            this.activeRequest == null)
            throw new IllegalStateException("Service run is already complete! Please initialize new run.");

        var deltaSeconds = Duration.between(this.activeStartTime, Instant.now()).getSeconds();
        var attemptCount = this.activeRunner.attemptCount + 1;
        var currentAverage = this.activeRunner.averageTimeSeconds;

        // Update Running Average
        this.activeRunner.averageTimeSeconds = MathHelpers.CalculateRunningAverage(currentAverage, deltaSeconds, attemptCount);
        this.activeRunner.attemptCount = attemptCount;

        return deltaSeconds;
    }

    public YoutubeDownloaderRequest GetRequest()
    {
        return this.activeRequest;
    }

    public ServiceRunnerVideo GetRunner()
    {
        return this.activeRunner;
    }
}
