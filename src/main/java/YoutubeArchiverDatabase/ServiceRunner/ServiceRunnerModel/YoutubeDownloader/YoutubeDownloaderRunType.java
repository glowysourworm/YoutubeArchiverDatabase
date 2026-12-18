package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader;

public enum YoutubeDownloaderRunType
{
    VideoMetadata(0),
    VideoComments(1),
    VideoLiveChat(2),
    VideoDescription(3),
    VideoSubtitleList(4),
    VideoDownload(5),
    VideoAudioDownload(6),
    ChannelVideoList(7),
    ChannelId(8);

    private int value;

    YoutubeDownloaderRunType(int value)
    {
        this.value = value;
    }

    public int getValue()
    {
        return this.value;
    }

    /// Returns description of the enum value
    /// @return The string description
    public String getDescription() throws UnsupportedOperationException
    {
        switch (this.value)
        {
            case 0: return "Video Metadata";
            case 1: return "Video Comments";
            case 2: return "Video Live Chat";
            case 3: return "Video Description";
            case 4: return "Video Subtitle List";
            case 5: return "Video Download";
            case 6: return "Audio Download (only)";
            case 7: return "Channel Video List";
            case 8: return "Channel Id";
            default:
                throw new UnsupportedOperationException("Unhandled YoutubeDownloaderRunType value");
        }
    }
}
