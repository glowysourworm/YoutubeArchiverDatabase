package YoutubeArchiverDatabase.Service.ServiceModel;

public enum EntityGroupTypes
{
    Root(0),
    Channels(1),
    Comments(2),
    LiveChats(3),
    Users(4),
    Videos(5);

    private final int value;

    EntityGroupTypes(int value)
    {
        this.value = value;
    }

    public int getValue()
    {
        return this.value;
    }

    public String getDescription()
    {
        switch (this.value)
        {
            case 0: return "All data lists";
            case 1: return "A group of channels described by a search filter";
            case 2: return "A group of comments described by a search filter";
            case 3: return "A group of live chats described by a search filter";
            case 4: return "A group of users described by a search filter";
            case 5: return "A group of videos described by a search filter";
            default:
                throw new IllegalArgumentException("Unknown EntityGroupTypes value " + this.value);
        }
    }
}
