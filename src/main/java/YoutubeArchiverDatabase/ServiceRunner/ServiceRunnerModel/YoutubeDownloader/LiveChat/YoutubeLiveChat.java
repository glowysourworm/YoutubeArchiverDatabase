package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import java.util.List;

public class YoutubeLiveChat
{
    public final List<YoutubeLiveChatMessage> liveChatMessages;
    public final String videoId;

    public YoutubeLiveChat(String videoId, List<YoutubeLiveChatMessage> liveChatMessages)
    {
        this.videoId = videoId;
        this.liveChatMessages = liveChatMessages;
    }
}
