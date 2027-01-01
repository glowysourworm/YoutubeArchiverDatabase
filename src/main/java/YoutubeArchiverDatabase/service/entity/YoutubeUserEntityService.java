package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.YoutubeUser;
import YoutubeArchiverDatabase.database.model.YoutubeUserOffline;
import YoutubeArchiverDatabase.service.YoutubeEntityHashCalculator;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.time.Instant;

public class YoutubeUserEntityService extends AnyEntityService
{
    public YoutubeUserEntityService(Session session)
    {
        super(session);
    }

    public EntityResult AddUpdate(YoutubeUser user)
    {
        // Procedure:  Create new offline entity if none exists. Add / Update
        //             will take care of persisting non-null data.
        //
        var offlineData = Find(YoutubeUserOffline.class, user.id);

        if (offlineData == null)
        {
            offlineData = new YoutubeUserOffline();
            offlineData.userId = user.id;
            offlineData.unread = true;
        }

        return AddUpdateImpl(user, offlineData);
    }

    public EntityResult AddUpdateImpl(YoutubeUser userData, YoutubeUserOffline userOfflineData)
    {
        if (userData == null ||  userOfflineData == null)
            throw new IllegalArgumentException("Invalid YoutubeUser data - must have a valid entity for insertion");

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
        var user = Find(YoutubeUser.class, userData.id);
        var userOffline = Find(YoutubeUserOffline.class, userOfflineData.userId);

        // Add
        if (user == null)
        {
            if (userOffline == null)
            {
                userOffline = YoutubeEntityMapper.Map(userOfflineData);

                // Youtube User Offline:  Unread
                userOffline.unread = true;
                userOffline.userId = userData.id;
            }

            // Youtube User (map from data)
            user = YoutubeEntityMapper.Map(userData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            user.hashValue = YoutubeEntityHashCalculator.CreateHashValue(user, userOffline);

            // Validate -> Add
            return Persist(user, userOffline);
        }
        // Update: Improper Storage
        else if (userOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Database entity/entities missing for YoutubeUser. Creating default(s):  " + userData.id)
                          .Publish();

            // Map Values: Scalars for the YoutubeUser
            user = YoutubeEntityMapper.Map(userData);

            // Youtube User Offline: Map / Create
            userOffline = YoutubeEntityMapper.Map(userOfflineData);

            // Youtube User:  Modified
            user.dateModified = Instant.now();

            // Youtube User Offline:  Unread
            userOffline.unread = true;

            // Hash Value
            user.hashValue = YoutubeEntityHashCalculator.CreateHashValue(user, userOffline);

            // Validate -> Add -> Update
            return Persist(user, userOffline);
        }

        // Update: Proper Storage
        else
        {
            var oldHashValue = user.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(userData, userOfflineData);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Update Existing
                user = YoutubeEntityMapper.Map(userData);
                userOffline = YoutubeEntityMapper.Map(userOfflineData);

                // Update Tracking
                user.dateModified = Instant.now();

                // Mark Unread
                userOffline.unread = true;

                // Update Hash Value
                user.hashValue = YoutubeEntityHashCalculator.CreateHashValue(user, userOffline);

                // Validate -> Update
                return Persist(user, userOffline);
            }
            else
                return EntityResult.Default();
        }
    }
}
