package YoutubeArchiverDatabase.Logging;

import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class LogMessage
{
    public String Message;
    public Throwable Error;
    public LogLevel Level;
    public LogOutputType OutputType;
    public OffsetDateTime Timestamp;
    public boolean IsLogInPlace;

    // {timestamp}   {level}   {message}
    private final static String MESSAGE_FORMAT = "%1s\t%2s\t%3s";

    public LogMessage()
    {
        this.Message = "";
        this.Error = null;
        this.Level = LogLevel.Info;
        this.OutputType = LogOutputType.System;
        this.Timestamp = Instant.now().atOffset(OffsetDateTime.now().getOffset());
        this.IsLogInPlace = false;
    }

    /// Uses Event Aggregator to notify listeners with the log message data
    public void Publish()
    {
        // -> Notify using event aggregator (this terminates the Fluent clauses)
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Publish(this);
    }

    /// Applies format args to the current message
    /// @param args Arguments with which to call String.format
    public LogMessage FormatWith(Object... args)
    {
        this.Message = String.format(this.Message, args);

        return this;
    }

    /// Formats for a terminal output (standard out)
    public String FormatForTerminalOutput()
    {
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        if (this.Error == null)
            return String.format(MESSAGE_FORMAT, formatter.format(this.Timestamp), this.Level.toString(), this.Message);

        else
        {
            // Message + Stack Trace
            var fullMessage =  Arrays.stream(this.Error.getStackTrace())
                                     .map(StackTraceElement::toString)
                                     .reduce(this.Message, (seed,element) ->
                                     {
                                         if (seed.isEmpty())
                                             return element;

                                         return seed + "\n" + element;
                                     });

            return String.format(MESSAGE_FORMAT, formatter.format(this.Timestamp), this.Level.toString(), fullMessage);
        }
    }
}
