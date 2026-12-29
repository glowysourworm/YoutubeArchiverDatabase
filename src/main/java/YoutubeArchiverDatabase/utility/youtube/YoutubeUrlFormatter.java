package YoutubeArchiverDatabase.utility.youtube;

public class YoutubeUrlFormatter
{
    private static final String VIDEO_URL = "https://www.youtube.com/watch?v=%1s";
    private static final String CHANNEL_URL = "https://www.youtube.com/channel/%1s";
    private static final String CHANNEL_URL_NAME = "https://www.youtube.com/%1s";
    private static final String COMMENT_URL = "https://www.youtube.com/watch?v=%1s&lc=%2s";

    public static String GetYoutubeVideoUrl(String videoId)
    {
        return String.format(VIDEO_URL, videoId);
    }
    public static String GetYoutubeChannelUrl(String channelId)
    {
        return String.format(CHANNEL_URL, channelId);
    }
    public static String GetYoutubeChannelUrl_Name(String channelName)
    {
        return String.format(CHANNEL_URL_NAME, channelName);
    }
    public static String GetYoutubeCommentUrl(String videoId, String commentId)
    {
        return String.format(COMMENT_URL, videoId, commentId);
    }

}
