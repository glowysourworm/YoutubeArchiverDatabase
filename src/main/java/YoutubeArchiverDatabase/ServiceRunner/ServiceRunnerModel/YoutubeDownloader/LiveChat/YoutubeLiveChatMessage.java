package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import java.time.Instant;

public class YoutubeLiveChatMessage
{
    public String id;
    public String authorSimpleName;
    public String authorImageUrl;
    public String authorChannelId;
    public Instant messageTimestamp;
    public Instant videoTimestamp;
    public String messageText;
}
