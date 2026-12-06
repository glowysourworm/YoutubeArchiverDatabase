package YoutubeArchiverDatabase.Event;

public class DatabaseChangedEventData
{
    public final boolean entitiesAdded;
    public final boolean entitiesModified;

    public DatabaseChangedEventData(boolean entitiesAdded, boolean entitiesModified)
    {
        this.entitiesAdded = entitiesAdded;
        this.entitiesModified = entitiesModified;
    }
}
