package YoutubeArchiverDatabase.Service.EventModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;

public class YoutubeVideoLiveChatCompleteEvent extends YoutubeDownloaderResponse<YoutubeLiveChat>
{
    public YoutubeVideoLiveChatCompleteEvent(YoutubeLiveChat payload, boolean result)
    {
        super(payload, result);
    }
}
