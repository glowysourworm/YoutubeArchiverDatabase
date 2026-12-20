package YoutubeArchiverDatabase.Logging;

import java.util.List;

public interface ILogger<T extends LogMessage>
{
    LogMessage Trace(String message);
    LogMessage Info(String message);
    LogMessage Warning(String message);
    LogMessage Error(String message);
    LogMessage Critical(String message);

    LogMessage Trace(String message, boolean inPlace);
    LogMessage Info(String message, boolean inPlace);
    LogMessage Warning(String message, boolean inPlace);
    LogMessage Error(String message, boolean inPlace);
    LogMessage Critical(String message, boolean inPlace);

    LogMessage Error(String message, Throwable error);
    LogMessage Critical(String message, Throwable error);

    List<LogMessage> GetMessages(LogLevel level);
}
