package YoutubeArchiverDatabase.Logging;

/// Log level of a log message
public enum LogLevel
{
    Trace(0),
    Info(1),
    Warning(2),
    Error(3),
    Critical(4);

    private final int value;

    LogLevel(int value)
    {
        this.value = value;
    }

    public int getValue()
    {
        return value;
    }
}
