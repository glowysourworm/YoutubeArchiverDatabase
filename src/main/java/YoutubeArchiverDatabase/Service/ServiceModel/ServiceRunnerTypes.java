package YoutubeArchiverDatabase.Service.ServiceModel;

public enum ServiceRunnerTypes
{
    VideoMetadata(1),
    VideoDownload(2),
    VideoComments(3),
    VideoLiveChat(4),
    ChannelVideoList(5);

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
            case 1: return "Video Metadata";
            case 2: return "Video Download";
            case 3: return "Video Comments";
            case 4: return "Video Live Chat";
            case 5: return "Channel Video List";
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
            case 1: return "A service runner that downloads a video's metadata on a regular basis. This does not include live chat; comments; or the video's description";
            case 2: return "A service runner that downloads the actual (desired) video on a regular basis.";
            case 3: return "A service runner that downloads a video's comments on a regular basis.";
            case 4: return "A service runner that downloads a video's live chat(s) on a regular basis.";
            case 5: return "A service runner that downloads a channel's video list on a regular basis.";
            default:
                throw new UnsupportedOperationException("Unhandled ServiceRunnerTypes value");
        }
    }
}
