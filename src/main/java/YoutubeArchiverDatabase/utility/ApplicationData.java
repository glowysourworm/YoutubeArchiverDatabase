package YoutubeArchiverDatabase.utility;

public class ApplicationData
{
    public static final String DatabaseName = "YoutubeArchiver";
    public static final String ApplicationName = "Youtube Archiver";

    /// Returns list of formats used by yt-dlp to store subtitles. See their documentation
    /// for more information. This list may change; but seems to be the default. The "best"
    /// format is added first for a default setting; and is supported as such by yt-dlp.
    /// @return
    public static String[] GetSubtitleFormats()
    {
        return new String[]{"best", "vtt", "srt", "ttml", "srv3", "srv2", "srv1", "json3"};
    }
}
