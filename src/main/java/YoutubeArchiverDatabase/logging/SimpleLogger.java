package YoutubeArchiverDatabase.logging;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/// Thread-safe simple logger
public class SimpleLogger implements ILogger<LogMessage>
{
    private final List<LogMessage> logMessages;
    private final int logCapacity = 100;
    private final LogOutputType logOutputType;

    public SimpleLogger(LogOutputType outputType)
    {
        this.logMessages = new CopyOnWriteArrayList<>();
        this.logOutputType = outputType;
    }

    public List<LogMessage> GetMessages(LogLevel level)
    {
        return this.logMessages
                   .stream()
                   .filter(message -> message.Level.getValue() >= level.getValue())
                   .toList();
    }

    public LogMessage Trace(String message)
    {
        return Trace(message, false);
    }
    public LogMessage Info(String message)
    {
        return Info(message, false);
    }
    public LogMessage Warning(String message)
    {
        return Warning(message, false);
    }
    public LogMessage Error(String message)
    {
        return Error(message, false);
    }
    public LogMessage Critical(String message)
    {
        return Critical(message, false);
    }

    public LogMessage Trace(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Trace, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public LogMessage Info(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Info, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public LogMessage Warning(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Warning, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public LogMessage Error(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Error, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public LogMessage Critical(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Critical, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }

    public LogMessage Trace(String message, Throwable error)
    {
        var log = FormatLog(message, error, LogLevel.Trace, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), false);

        LogImpl(log);

        return log;
    }
    public LogMessage Error(String message, Throwable error)
    {
        var log = FormatLog(message, error, LogLevel.Error, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), false);

        LogImpl(log);

        return log;
    }
    public LogMessage Critical(String message, Throwable error)
    {
        var log = FormatLog(message, error, LogLevel.Critical, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), false);

        LogImpl(log);

        return log;
    }

    private LogMessage FormatLog(String message, Throwable error, LogLevel level, LogOutputType outputType,  OffsetDateTime dateTime, boolean logInPlace)
    {
        var log =  new LogMessage();

        log.OutputType = outputType;
        log.Level = level;
        log.Error = error;
        log.Message = message;
        log.Timestamp = dateTime;
        log.IsLogInPlace = logInPlace;

        return log;
    }

    private void LogImpl(LogMessage logMessage)
    {
        if (this.logMessages.size() >= this.logCapacity)
        {
            this.logMessages.removeFirst();
        }

        try
        {
            this.logMessages.add(logMessage);
        }
        catch (Exception e)
        {
            // CAN'T LOG!  ^_^
        }
    }
}
