package YoutubeArchiverDatabase.Event;

import YoutubeArchiverDatabase.Service.ServiceModel.SessionResult;

public class DatabaseChangedEventData
{
    public final SessionResult result;

    public DatabaseChangedEventData(SessionResult result)
    {
        this.result = result;
    }
}
