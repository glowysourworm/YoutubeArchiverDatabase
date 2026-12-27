package YoutubeArchiverDatabase.Utility;

import YoutubeArchiverDatabase.Logging.*;

import java.util.ArrayList;
import java.util.List;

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
    public static List<LogMessage> Get(LogLevel level, boolean system, boolean database, boolean serviceRunner, boolean youtubeDownloader)
    {
        var result = new ArrayList<LogMessage>();

        if (system)
            result.addAll(systemLogger.GetMessages(level));

        if (database)
            result.addAll(databaseLogger.GetMessages(level));

        if (serviceRunner)
            result.addAll(serviceRunnerLogger.GetMessages(level));

        if (youtubeDownloader)
            result.addAll(youtubeDownloaderLogger.GetMessages(level));

        return result;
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
