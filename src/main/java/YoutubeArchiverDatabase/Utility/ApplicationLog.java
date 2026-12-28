package YoutubeArchiverDatabase.Utility;

import YoutubeArchiverDatabase.Logging.*;

import java.util.ArrayList;
import java.util.List;

public class ApplicationLog
{
    private static final ILogger<LogMessage> systemLogger = new SimpleLogger(LogOutputType.System);
    private static final ILogger<LogMessage> databaseLogger = new SimpleLogger(LogOutputType.Database);
    private static final ILogger<LogMessage> serviceRunnerLogger = new SimpleLogger(LogOutputType.ServiceRunner);
    private static final ILogger<TerminalLogMessage> youtubeDownloaderLogger = new TerminalLogger(LogOutputType.YoutubeDownloader);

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
    public static ILogger<TerminalLogMessage> YoutubeDownloader()
    {
        return youtubeDownloaderLogger;
    }
}
