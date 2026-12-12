package YoutubeArchiverDatabase.Model.ServiceModel;

public enum ServiceRunnerTypes
{
    Video(1),
    Channel(2),
    User(3);

    private final int value;

    ServiceRunnerTypes(int value)
    {
        this.value = value;
    }

    public int getValue()
    {
        return this.value;
    }

    /// Returns name of the enum value
    /// @return The string name
    public String getName() throws UnsupportedOperationException
    {
        switch (this.value)
        {
            case 1: return "Video";
            case 2: return "Channel";
            case 3: return "User";
            default:
                throw new UnsupportedOperationException("Unhandled ServiceRunnerTypes value");
        }
    }

    /// Returns description of the service runner
    /// @return The string description
    public String getDescription() throws UnsupportedOperationException
    {
        switch (this.value)
        {
            case 1: return "A service runner that downloads a video's data on a regular basis.";
            case 2: return "A service runner that downloads a video's comments on a regular basis.";
            case 3: return "A service runner that downloads a channel's data on a regular basis (which includes just basic metadata; and video lists).";
            default:
                throw new UnsupportedOperationException("Unhandled ServiceRunnerTypes value");
        }
    }
}
