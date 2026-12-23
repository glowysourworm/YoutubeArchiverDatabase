package YoutubeArchiverDatabase.Service.ServiceModel;

public class SessionResult
{
    /// Set to true if the session was successful
    private boolean result;

    /// Set to true if there have been any database changes that must be published
    private boolean changesCommitted;

    private int transactionsAddCount;
    private int transactionsUpdateCount;
    private int transactionsDeleteCount;
    private int transactionsFailedCount;

    public SessionResult()
    {
        this.result = true;     // AND next result(s)
        this.changesCommitted = false;
    }

    public static SessionResult From(boolean success, SessionResultType type)
    {
        var result = new SessionResult();

        result.AddResult(success, type);

        return result;
    }

    public void AddResult(boolean result, SessionResultType type)
    {
        this.result &= result;

        switch (type)
        {
            case Select:
                break;
            case Add:
                this.transactionsAddCount++;
                this.changesCommitted |= result;
                break;
            case Update:
                this.transactionsUpdateCount++;
                this.changesCommitted |= result;
                break;
            case AddUpdate:
                this.transactionsUpdateCount++;
                this.changesCommitted |= result;
                break;
            case Delete:
                this.transactionsDeleteCount++;
                this.changesCommitted |= result;
                break;
            case Failed:
                this.transactionsFailedCount++;
                break;
            default:
                throw new IllegalArgumentException("Unhandled SessionResultType");
        }
    }

    public boolean GetResult()
    {
        return this.result;
    }
    public boolean GetChangesMade()
    {
        return this.changesCommitted;
    }
    public int GetAddedCount()
    {
        return this.transactionsAddCount;
    }
    public int GetUpdatedCount()
    {
        return this.transactionsUpdateCount;
    }
    public int GetDeletedCount()
    {
        return this.transactionsDeleteCount;
    }
    public int GetFailedCount()
    {
        return this.transactionsFailedCount;
    }
}
