package YoutubeArchiverDatabase.event;

import YoutubeArchiverDatabase.service.model.SessionResult;

public class DatabaseChangedEventData
{
    public final SessionResult result;

    public DatabaseChangedEventData(SessionResult result)
    {
        this.result = result;
    }
}
