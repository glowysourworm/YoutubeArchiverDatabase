package YoutubeArchiverDatabase.logging;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TerminalLogger implements ILogger<TerminalLogMessage>
{
    private final List<TerminalLogMessage> logMessages;
    private final int logCapacity = 100;
    private final LogOutputType logOutputType;

    public TerminalLogger(LogOutputType outputType)
    {
        this.logOutputType = outputType;
        this.logMessages = new CopyOnWriteArrayList<>();

    }

    public List<TerminalLogMessage> GetMessages(LogLevel level)
    {
        return this.logMessages
                .stream()
                .filter(message -> message.Level.getValue() >= level.getValue())
                .toList();
    }

    public TerminalLogMessage Trace(String message)
    {
        return Trace(message, false);
    }
    public TerminalLogMessage Info(String message)
    {
        return Info(message, false);
    }
    public TerminalLogMessage Warning(String message)
    {
        return Warning(message, false);
    }
    public TerminalLogMessage Error(String message)
    {
        return Error(message, false);
    }
    public TerminalLogMessage Critical(String message)
    {
        return Critical(message, false);
    }

    public TerminalLogMessage Trace(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Trace, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public TerminalLogMessage Info(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Info, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public TerminalLogMessage Warning(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Warning, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public TerminalLogMessage Error(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Error, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }
    public TerminalLogMessage Critical(String message, boolean inPlace)
    {
        var log = FormatLog(message, null, LogLevel.Critical, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), inPlace);

        LogImpl(log);

        return log;
    }

    public TerminalLogMessage Trace(String message, Throwable error)
    {
        var log = FormatLog(message, error, LogLevel.Trace, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), false);

        LogImpl(log);

        return log;
    }
    public TerminalLogMessage Error(String message, Throwable error)
    {
        var log = FormatLog(message, error, LogLevel.Error, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), false);

        LogImpl(log);

        return log;
    }
    public TerminalLogMessage Critical(String message, Throwable error)
    {
        var log = FormatLog(message, error, LogLevel.Critical, this.logOutputType, Instant.now().atOffset(ZoneOffset.UTC), false);

        LogImpl(log);

        return log;
    }

    private TerminalLogMessage FormatLog(String message, Throwable error, LogLevel level, LogOutputType outputType, OffsetDateTime dateTime, boolean logInPlace)
    {
        var log =  new TerminalLogMessage();

        log.OutputType = outputType;
        log.Level = level;
        log.Error = error;
        log.Message = message;
        log.Timestamp = dateTime;
        log.IsLogInPlace = logInPlace;

        // Parses out yt-dlp terminal related info
        log.ParseTypeInformation();

        return log;
    }

    private void LogImpl(TerminalLogMessage logMessage)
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
