package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.YoutubeChat;
import YoutubeArchiverDatabase.database.model.YoutubeVideo;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

public class YoutubeLiveChatEntityService extends AnyEntityService
{
    private final YoutubeChatEntityService youtubeChatEntityService;

    public YoutubeLiveChatEntityService(Session session)
    {
        super(session);

        this.youtubeChatEntityService = new YoutubeChatEntityService(session);
    }

    public EntityResult ApplyYoutubeLiveChat(YoutubeLiveChat liveChat)
    {
        var entityResult = EntityResult.Default();

        // Verify YoutubeVideo
        var youtubeVideo = Find(YoutubeVideo.class, liveChat.videoId);

        if (youtubeVideo == null)
        {
            ApplicationLog.Database().Trace("Cannot find YoutubeVideo:  " + liveChat.videoId).Publish();

            return EntityResult.Error("Cannot find YoutubeVideo:  " + liveChat.videoId);
        }

        // Add / Update YoutubeChat(s)
        for (var chat : liveChat.liveChatMessages)
        {
            var youtubeChat = Find(YoutubeChat.class, chat.id);

            if (youtubeChat == null)
                youtubeChat = new YoutubeChat();

            youtubeChat.id = chat.id;
            youtubeChat.message = chat.messageText;
            youtubeChat.postedTimestamp = chat.messageTimestamp;
            youtubeChat.userChannelId =  chat.authorChannelId;
            youtubeChat.userImageUrl = chat.authorImageUrl;
            youtubeChat.userSimpleName = chat.authorSimpleName;
            youtubeChat.videoId = youtubeVideo.id;
            youtubeChat.videoTimestamp = chat.videoTimestamp;

            // YoutubeChat:  Add / Update
            entityResult.Merge(this.youtubeChatEntityService.AddUpdate(youtubeChat));
        }

        return entityResult;
    }
}
