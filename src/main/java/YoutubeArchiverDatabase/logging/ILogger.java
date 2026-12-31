package YoutubeArchiverDatabase.logging;

import java.util.List;

public interface ILogger<T extends LogMessage>
{
    T Trace(String message);
    T Info(String message);
    T Warning(String message);
    T Error(String message);
    T Critical(String message);

    T Trace(String message, boolean inPlace);
    T Info(String message, boolean inPlace);
    T Warning(String message, boolean inPlace);
    T Error(String message, boolean inPlace);
    T Critical(String message, boolean inPlace);

    T Trace(String message, Throwable error);
    T Error(String message, Throwable error);
    T Critical(String message, Throwable error);

    List<T> GetMessages(LogLevel level);
}
