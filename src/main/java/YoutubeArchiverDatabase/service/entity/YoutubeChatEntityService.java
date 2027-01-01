package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.YoutubeChat;
import YoutubeArchiverDatabase.database.model.YoutubeChatOffline;
import YoutubeArchiverDatabase.service.YoutubeEntityHashCalculator;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.time.Instant;

public class YoutubeChatEntityService extends AnyEntityService
{
    public YoutubeChatEntityService(Session session)
    {
        super(session);
    }

    public EntityResult AddUpdate(YoutubeChat chat)
    {
        // Procedure:  Create new offline entity if none exists. Add / Update
        //             will take care of persisting non-null data.
        //
        var offlineData = Find(YoutubeChatOffline.class, chat.id);

        if (offlineData == null)
        {
            offlineData = new YoutubeChatOffline();
            offlineData.chatId = chat.id;
            offlineData.unread = true;
        }

        return AddUpdateImpl(chat, offlineData);
    }

    public EntityResult AddUpdateImpl(YoutubeChat chatData, YoutubeChatOffline chatOfflineData)
    {
        if (chatData == null || chatOfflineData == null)
            throw new IllegalArgumentException("Must have a valid YoutubeChat and YoutubeChatOffline entity for insertion");

        // Procedure:
        //
        // 1) Check for existing data
        // 2) If existing data, map new data checking hash values
        //      -> Hash Value (new):   Create / Store Historical Comment
        //      -> Hash Value (equal): Complete session (nothing to do)
        // 3) Else
        //      -> Fix Improper Storage:  Missing (FK) entities
        //      -> Repeat #2 (no historical comment)
        //

        // Lookup Existing Data
        var chat = Find(YoutubeChat.class, chatData.id);
        var chatOffline = Find(YoutubeChatOffline.class, chatOfflineData.chatId);

        // Add
        if (chat == null)
        {
            if (chatOffline == null)
            {
                chatOffline = YoutubeEntityMapper.Map(chatOfflineData);
                chatOffline.unread = true;
                chatOffline.chatId = chatData.id;
            }

            // Youtube Chat (map from data)
            chat = YoutubeEntityMapper.Map(chatData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            chat.hashValue = YoutubeEntityHashCalculator.CreateHashValue(chat, chatOffline);

            // Validate -> Add
            return Persist(chat,chatOffline);
        }

        // Update: Improper Storage
        else if (chatOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Database entity/entities missing for YoutubeChat. Creating default(s):  " + chatData.id)
                          .Publish();

            // Map Values: Scalars for the YoutubeChat
            chat = YoutubeEntityMapper.Map(chatData);

            // Youtube Chat Offline: Map / Create
            chatOffline = YoutubeEntityMapper.Map(chatOfflineData);

            // Youtube Chat:  Modified
            chat.dateModified = Instant.now();

            // Youtube Chat Offline:  Unread
            chatOffline.unread = true;

            // Hash Value
            chat.hashValue = YoutubeEntityHashCalculator.CreateHashValue(chat, chatOffline);

            // Validate -> Add -> Update
            return Persist(chat, chatOffline);
        }

        // Update: Proper Storage
        else
        {
            var oldHashValue = chat.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(chatData, chatOfflineData);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Update Existing
                chat = YoutubeEntityMapper.Map(chatData);
                chatOffline = YoutubeEntityMapper.Map(chatOfflineData);

                // Update Tracking
                chat.dateModified = Instant.now();

                // Mark Unread
                chatOffline.unread = true;

                // Update Hash Value
                chat.hashValue = YoutubeEntityHashCalculator.CreateHashValue(chat, chatOffline);

                // Validate -> Update
                return Persist(chat, chatOffline);
            }
            else
                return EntityResult.Default();
        }
    }
}
