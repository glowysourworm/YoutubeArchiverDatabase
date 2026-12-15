package YoutubeArchiverDatabase.Utility;

import YoutubeArchiverDatabase.Logging.ILogger;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Logging.LogOutputType;
import YoutubeArchiverDatabase.Logging.SimpleLogger;

public class ApplicationLog
{
    private static final ILogger<LogMessage> systemLogger = new SimpleLogger(LogOutputType.System);
    private static final ILogger<LogMessage> databaseLogger = new SimpleLogger(LogOutputType.Database);
    private static final ILogger<LogMessage> serviceRunnerLogger = new SimpleLogger(LogOutputType.ServiceRunner);
    private static final ILogger<LogMessage> youtubeDownloaderLogger = new SimpleLogger(LogOutputType.YoutubeDownloader);

    public static ILogger<LogMessage> Get(LogOutputType logOutputType)
    {
        switch (logOutputType)
        {
            case System: return systemLogger;
            case Database: return databaseLogger;
            case ServiceRunner: return serviceRunnerLogger;
            case YoutubeDownloader: return youtubeDownloaderLogger;
            default: throw new IllegalArgumentException("Unhandled log output type");
        }
    }
    public static ILogger<LogMessage> System()
    {
        return systemLogger;
    }
    public static ILogger<LogMessage> Database()
    {
        return databaseLogger;
    }
    public static ILogger<LogMessage> ServiceRunner()
    {
        return serviceRunnerLogger;
    }
    public static ILogger<LogMessage> YoutubeDownloader()
    {
        return youtubeDownloaderLogger;
    }
}
