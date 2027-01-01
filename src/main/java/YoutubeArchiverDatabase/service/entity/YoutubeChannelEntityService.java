package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.YoutubeChannel;
import YoutubeArchiverDatabase.database.model.YoutubeChannelOffline;
import YoutubeArchiverDatabase.service.YoutubeEntityHashCalculator;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.time.Instant;
import java.util.List;

public class YoutubeChannelEntityService extends AnyEntityService
{
    public YoutubeChannelEntityService(Session session)
    {
        super(session);
    }

    public EntityResult AddUpdate(YoutubeChannel channel)
    {
        // Procedure:  Create new offline entity if none exists. Add / Update
        //             will take care of persisting non-null data.
        //
        var channelOffline = Find(YoutubeChannelOffline.class, channel.id);

        if (channelOffline == null)
        {
            channelOffline = new YoutubeChannelOffline();
            channelOffline.unread = true;
            channelOffline.channelId = channel.id;
        }

        return AddUpdateImpl(channel, channelOffline);
    }
    public EntityResult AddUpdateBulkChannelsFromViews(List<ChannelView> channels)
    {
        var result = EntityResult.Default();

        for(ChannelView channelView : channels)
        {
            // First, look up the channel from the view
            var channel = Find(YoutubeChannel.class, channelView.id);
            var channelOffline = new YoutubeChannelOffline();

            if (channel == null)
                channel = new YoutubeChannel();

            channel.id = channelView.id;
            channel.name = channelView.name;
            channel.title = channelView.title;
            channel.description = channelView.description;
            channel.owned = channelView.owned;
            channel.subscribed = channelView.subscribed;
            channel.verified = channelView.verified;
            channel.followerCount = channelView.followerCount;
            channel.dateModified = channelView.dateModified;
            channel.dateCreated = channelView.dateCreated;
            channel.dateDeleted = channelView.dateDeleted;
            channel.dateDeletedOnline = channelView.dateDeletedOnline;

            channelOffline.channelId = channelView.id;
            channelOffline.note = channelView.note;
            channelOffline.unread = channelView.unread;
            channelOffline.important = channelView.important;
            channelOffline.suspicious = channelView.suspicious;
            channelOffline.malicious = channelView.malicious;

            channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

            result.Merge(AddUpdateImpl(channel, channelOffline));
        }

        return result;
    }

    private EntityResult AddUpdateImpl(YoutubeChannel channelData, YoutubeChannelOffline channelOfflineData)
    {
        if (channelData == null || channelOfflineData == null)
            throw new IllegalArgumentException("Must have a valid YoutubeChannel and YoutubeChannelOffline for database insertion.");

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
        var channel = Find(YoutubeChannel.class, channelData.id);
        var channelOffline = Find(YoutubeChannelOffline.class, channelOfflineData.channelId);

        // Add
        if (channel == null)
        {
            if (channelOffline == null)
            {
                channelOffline = new YoutubeChannelOffline();
                channelOffline.unread = true;
                channelOffline.channelId = channelData.id;
            }

            // Youtube Channel (map from data)
            channel = YoutubeEntityMapper.Map(channelData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

            // Validate -> Add
            return Persist(channel, channelOffline);
        }

        // Update: Improper Storage
        else if (channelOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Database entity/entities missing for YoutubeChannel. Creating default(s):  " + channelData.id)
                          .Publish();

            // Map Values: Scalars for the YoutubeChannel
            channel = YoutubeEntityMapper.Map(channelData);

            // Youtube Channel Offline: Map / Create
            channelOffline = YoutubeEntityMapper.Map(channelOfflineData);

            // Youtube Channel:  Modified
            channel.dateModified = Instant.now();

            // Youtube Channel Offline:  Unread
            channelOffline.unread = true;

            // Hash Value
            channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

            // Validate -> Add -> Update
            return Persist(channel, channelOffline);
        }

        // Update: Proper Storage
        else
        {
            var oldHashValue = channel.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(channelData, channelOfflineData);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Update Existing
                channel = YoutubeEntityMapper.Map(channelData);
                channelOffline = YoutubeEntityMapper.Map(channelOfflineData);

                // Update Tracking
                channel.dateModified = Instant.now();

                // Mark Unread
                channelOffline.unread = true;

                // Update Hash Value
                channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

                // Validate -> Update
                return Persist(channel, channelOffline);
            }
            else
                return EntityResult.Default();
        }
    }
}
