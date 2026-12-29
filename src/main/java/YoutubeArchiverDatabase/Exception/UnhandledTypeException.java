package YoutubeArchiverDatabase.Exception;

public class UnhandledTypeException extends Error
{
    public UnhandledTypeException()
    {
        super();
    }
    public UnhandledTypeException(String message)
    {
        super(message);
    }
    public UnhandledTypeException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
