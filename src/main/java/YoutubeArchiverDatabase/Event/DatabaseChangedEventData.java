package YoutubeArchiverDatabase.Event;

import YoutubeArchiverDatabase.Service.SessionResult;

public class DatabaseChangedEventData
{
    public final SessionResult result;

    public DatabaseChangedEventData(SessionResult result)
    {
        this.result = result;
    }
}
