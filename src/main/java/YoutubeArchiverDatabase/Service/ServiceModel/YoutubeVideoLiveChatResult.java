package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;

public class YoutubeVideoLiveChatResult extends YoutubeDownloaderResult
{
    public YoutubeVideoLiveChatResult(YoutubeLiveChat liveChat)
    {
        super(liveChat, liveChat != null);
    }

    public YoutubeLiveChat GetLiveChat()
    {
        return (YoutubeLiveChat)this.payload;
    }
}
