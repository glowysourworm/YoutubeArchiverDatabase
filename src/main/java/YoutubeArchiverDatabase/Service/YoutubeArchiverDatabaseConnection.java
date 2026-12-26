package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.DatabaseChangedEventData;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import YoutubeArchiverDatabase.Service.ServiceModel.SessionResult;
import YoutubeArchiverDatabase.Service.ServiceModel.SessionResultType;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import jakarta.persistence.ParameterMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.io.Closeable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

class YoutubeArchiverDatabaseConnection implements AutoCloseable
{
    // Application Configuration
    private final YoutubeArchiverConfiguration configuration;

    // Stored Procedures
    private static final String VideoDeleteStoredProcedure = "DeleteVideo";
    private static final String VideoDeleteStoredProcedure_Parameter = "VideoId";

    private static final String ChannelDeleteStoredProcedure = "DeleteChannel";
    private static final String ChannelDeleteStoredProcedure_Parameter = "ChannelId";

    // Hibernate:  Session Factory
    //
    //             1) Thread Safe
    //             2) Keep alive for the application, close on shutdown
    //             3) Create session instances (not thread safe)
    //
    // We'll use a null-reference to indicate that it needs to be opened the
    // first time. Then, it may be used to create sessions.
    //
    private static SessionFactory sessionFactory;

    public YoutubeArchiverDatabaseConnection(YoutubeArchiverConfiguration config)
    {
        this.configuration = config;
    }

    /// Returns collection of entities for the specified type
    ///
    /// @param <T> Type of entity
    /// @return Collection entities (loaded according to the persistence configuration)
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntities(Class<T> type)
    {
        var result = new AtomicReference<List<T>>();

        if (ExecuteDB(session ->
                      {
                          session.beginTransaction();

                          var collection = session.createNativeQuery(
                                                          String.format("SELECT * FROM %1s", type.getSimpleName()), type)
                                                  .getResultList();

                          result.set(collection);

                          session.clear();
                          session.close();

                          return SessionResult.From(collection != null, SessionResultType.Select);
                      }))
            return result.get();

        return new ArrayList<>();
    }

    public <T extends YoutubeArchiverEntityBase> EntityPagedResult<T> GetEntitiesPaged(Class<T> type, int pageNumber,
                                                                                       int pageSize)
    {
        // Skip where query if null
        return GetEntitiesPaged(type, null, pageNumber, pageSize);
    }

    public <T extends YoutubeArchiverEntityBase> EntityPagedResult<T> GetEntitiesPaged(Class<T> type, SearchFilterModel query, int pageNumber, int pageSize)
    {
        if (pageNumber < 1 || pageSize <= 0)
            throw new IllegalArgumentException("Illegal page number or page size");

        var result = new AtomicReference<List<T>>();
        var count = new AtomicLong();
        var searchCount = new AtomicLong();

        if (ExecuteDB(session ->
        {
              session.beginTransaction();

              // Build Queries
              var collectionCQ = YoutubeArchiverQueryBuilder.SelectFromWhere(session, type, query);
              var countCQ = YoutubeArchiverQueryBuilder.SelectCountFromWhere(session, type, SearchFilterModel.Default());    // No Where
              var searchCountCQ =  YoutubeArchiverQueryBuilder.SelectCountFromWhere(session, type, query);

              // Limit + Offset (paging)
              var collectionQuery = session.createQuery(collectionCQ)
                                           .setFirstResult((pageNumber - 1) * pageSize)
                                           .setMaxResults(pageSize);

              var countQuery = session.createQuery(countCQ);
              var searchCountQuery = session.createQuery(searchCountCQ);

              var collectionSQL = collectionQuery.unwrap(org.hibernate.query.Query.class).getQueryString();
              var countSQL = countQuery.unwrap(org.hibernate.query.Query.class).getQueryString();
              var searchCountSQL = searchCountQuery.unwrap(org.hibernate.query.Query.class).getQueryString();

              // SQL Logging
              ApplicationLog.Database()
                            .Trace(collectionSQL)
                            .Publish();
              ApplicationLog.Database()
                            .Trace(countSQL)
                            .Publish();
              ApplicationLog.Database()
                            .Trace(searchCountSQL)
                            .Publish();

              // Table Page Result
              var collection = collectionQuery.getResultList();

              // Count Result
              var countResult = countQuery.getSingleResult();

              // Search Count Result
              var searchCountResult = searchCountQuery.getSingleResult();

              result.set(collection);
              count.set(countResult == null ? 0L : countResult);
              searchCount.set(searchCountResult == null ? 0L : searchCountResult);

              session.clear();
              session.close();

              return SessionResult.From(collection != null, SessionResultType.Select);
        }))
        {
            return new EntityPagedResult<>(result.get(),
                                           count.get(),
                                           searchCount.get(),
                                           Math.ceilDiv((int)searchCount.get(), pageSize),
                                           pageNumber - 1, pageSize);
        }

        return new EntityPagedResult<>(new ArrayList<>(), 0, 0, 0, 0, pageSize);
    }

    /// Returns entities of the specified type; and applies where clause to the query. This clause should
    /// be in native SQL.
    ///
    /// @param type        Type of entity to query
    /// @param whereClause Where clause (native SQL)
    /// @param <T>         Type of entity to query
    /// @return List of query results
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntitiesWhere(Class<T> type, String whereClause)
    {
        var result = new AtomicReference<List<T>>();

        if (ExecuteDB(session ->
                      {
                          session.beginTransaction();

                          var query = String.format("SELECT * FROM %1s WHERE %2s", type.getSimpleName(), whereClause);
                          var collection = session.createNativeQuery(query, type)
                                                  .getResultList();

                          result.set(collection);

                          session.clear();
                          session.close();

                          return SessionResult.From(collection != null, SessionResultType.Select);
                      }))
            return result.get();

        return new ArrayList<>();
    }

    /// Returns entity with primary key specified by a String
    ///
    /// @param type Type of entity
    /// @param id   String ID of the entity (primary key)
    /// @param <T>  Type of entity
    /// @return Loaded entity
    public <T extends YoutubeArchiverEntityBase> T GetEntity(Class<T> type, String id)
    {
        var result = new AtomicReference<T>();

        if (ExecuteDB(session ->
                      {
                          var entity = session.find(type, id);

                          result.set(entity);

                          session.clear();
                          session.close();

                          return SessionResult.From(entity != null, SessionResultType.Select);
                      }))
            return result.get();

        return null;
    }

    /// Returns the first entity described by the JPA Criteria query defined by the <code>SearchFilterModel</code>
    /// @param type Type of entity
    /// @param search Search filter defined by user code
    /// @return Loaded entity
    public <T extends YoutubeArchiverEntityBase> T GetEntityWhere(Class<T> type, SearchFilterModel search)
    {
        var result = new AtomicReference<T>();

        if (ExecuteDB(session ->
        {
            // JPA Criteria Query
            var criteriaQuery = YoutubeArchiverQueryBuilder.SelectFromWhere(session, type, search);

            // Get First Result
            var list = session.createQuery(criteriaQuery).getResultList();
            var entity = list.isEmpty() ? null : list.get(0);

            result.set(entity);

            session.clear();
            session.close();

            return SessionResult.From(entity != null, SessionResultType.Select);
        }))
            return result.get();

        return null;
    }
    public <T extends YoutubeArchiverEntityBase> Long GetEntityCountWhere(Class<T> type, SearchFilterModel fieldQuery)
    {
        var result = new AtomicLong(0);

        if (ExecuteDB(session ->
        {
            var countQuery = YoutubeArchiverQueryBuilder.SelectCountFromWhere(session, type, fieldQuery);
            var count = session.createQuery(countQuery)
                               .getSingleResult();

            result.set(count == null ? 0 : count);

            session.clear();
            session.close();

            return SessionResult.From(true, SessionResultType.Select);
        }))
            return result.get();

        return 0L;
    }

    /// Returns the live chat (session messages) for this video. Returns an empty list by default.
    ///
    /// @param videoId Id of the video entity
    /// @return Set of live chat messages for the video
    public List<YoutubeChat> GetLiveChatForVideo(String videoId)
    {
        if (videoId == null || videoId.isBlank())
            throw new IllegalArgumentException("Invalid video Id");

        var result = new AtomicReference<List<YoutubeChat>>();

        if (ExecuteDB(session ->
        {
            var query = String.format("SELECT * FROM %1s WHERE videoId='%2s' ORDER BY videoTimestamp;",
                                    YoutubeChat.class.getSimpleName(),
                                    videoId);

            var collection = session.createNativeQuery(query, YoutubeChat.class)
                                  .getResultList();

            result.set(collection);

            session.clear();
            session.close();

            return SessionResult.From(collection != null, SessionResultType.Select);
        }))
            return result.get();

        return new ArrayList<>();
    }

    public boolean DeleteVideoStoredProcedure(String videoId)
    {
        if (videoId == null || videoId.isBlank())
            throw new IllegalArgumentException("Invalid video Id");

        return ExecuteDB(session ->
        {
            var call = session.createStoredProcedureCall(VideoDeleteStoredProcedure);

            call.registerParameter(VideoDeleteStoredProcedure_Parameter, String.class, ParameterMode.IN);
            call.setParameter(VideoDeleteStoredProcedure_Parameter, videoId);
            var result = call.execute();

            session.clear();
            session.close();

            return SessionResult.From(result, SessionResultType.Delete);
        });
    }

    public boolean DeleteChannelStoredProcedure(String channelId)
    {
        if (channelId == null || channelId.isBlank())
            throw new IllegalArgumentException("Invalid channel Id");

        return ExecuteDB(session ->
        {
            var call = session.createStoredProcedureCall(ChannelDeleteStoredProcedure);

            call.registerParameter(ChannelDeleteStoredProcedure_Parameter, String.class, ParameterMode.IN);
            call.setParameter(ChannelDeleteStoredProcedure_Parameter, channelId);
            var result = call.execute();

            session.clear();
            session.close();

            return SessionResult.From(result, SessionResultType.Delete);
        });
    }

    public boolean AddUpdate(YoutubeVideo video, YoutubeVideoExtension videoExtension, YoutubeVideoOffline videoOffline)
    {
        // AddUpdate (YoutubeVideo, YoutubeVideoExtension YoutubeVideoOffline)
        return AddUpdate(video, (session, v) -> this.AddUpdate(session, video, videoExtension, videoOffline));
    }

    public boolean AddUpdate(YoutubeVideo video)
    {
        // AddUpdate (YoutubeVideo, YoutubeVideoExtension YoutubeVideoOffline)
        return AddUpdate(video, (session, v) -> this.AddUpdate(session, v, null, null));
    }

    public boolean AddUpdate(YoutubeComment comment)
    {
        // AddUpdate (YoutubeComment, YoutubeCommentOffline)
        return AddUpdate(comment, (session, c) -> this.AddUpdate(session, c, null));
    }

    public boolean AddUpdate(YoutubeChat chat)
    {
        // AddUpdate (YoutubeChat, YoutubeChatOffline)
        return AddUpdate(chat, (session, c) -> this.AddUpdate(session, c, null));
    }

    public boolean AddUpdate(YoutubeUser user)
    {
        // AddUpdate (YoutubeUser, YoutubeUserOffline)
        return AddUpdate(user, (session, u) -> this.AddUpdate(session, u, null));
    }

    public boolean AddUpdate(YoutubeChannel channel)
    {
        // AddUpdate (YoutubeChannel, YoutubeChannelOffline)
        return AddUpdate(channel, (session, c) -> this.AddUpdate(session, c, null));
    }

    public boolean AddUpdate(ServiceRunnerVideo serviceRunner)
    {
        if (serviceRunner == null || serviceRunner.videoId == null ||  serviceRunner.videoId.isBlank())
            throw new IllegalArgumentException("Invalid ServiceRunnerVideo data");

        return AddUpdate(serviceRunner, (session, data) ->
        {
            var existing = data.id != null ? session.find(ServiceRunnerVideo.class, data.id) : null;
            var video = session.find(YoutubeVideo.class, data.videoId);

            if (video == null)
            {
                ApplicationLog.Database().Error("Missing video id for service runner: " + data.id).Publish();
                return false;
            }

            // Add
            if (existing == null)
            {
                existing = YoutubeEntityMapper.Map(data);
                existing.videoId = data.videoId;

                // Validate -> Add
                return Add(session, existing);
            }

            // Update
            else
            {
                existing = YoutubeEntityMapper.Map(data);

                // Validate -> Update
                return Update(session, existing);
            }
        });
    }
    public boolean AddUpdate(ServiceRunnerChannel serviceRunner)
    {
        if (serviceRunner == null || serviceRunner.channelId == null ||  serviceRunner.channelId.isBlank())
            throw new IllegalArgumentException("Invalid ServiceRunnerChannel data");

        return AddUpdate(serviceRunner, (session, data) ->
        {
            var existing = data.id != null ? session.find(ServiceRunnerChannel.class, data.id) : null;
            var video = session.find(YoutubeChannel.class, data.channelId);

            if (video == null)
            {
                ApplicationLog.Database().Error("Missing channel id for service runner: " + data.id).Publish();
                return false;
            }

            // Add
            if (existing == null)
            {
                existing = YoutubeEntityMapper.Map(data);
                existing.channelId = data.channelId;

                // Validate -> Add
                return Add(session, existing);
            }

            // Update
            else
            {
                existing = YoutubeEntityMapper.Map(data);

                // Validate -> Update
                return Update(session, existing);
            }
        });
    }

    public boolean AddUpdateBulkChats(List<YoutubeChat> chats)
    {
        return AddUpdateBulk(chats, (session, chat) -> AddUpdate(session, chat, null));
    }

    public boolean AddUpdateBulkComments(List<YoutubeComment> comments)
    {
        return AddUpdateBulk(comments, (session, comment) -> AddUpdate(session, comment, null));
    }

    public boolean AddUpdateBulkVideos(List<YoutubeVideo> videos)
    {
        return AddUpdateBulk(videos, (session, video) -> AddUpdate(session, video, null, null));
    }

    public boolean AddUpdateBulkChannels(List<YoutubeChannel> channels)
    {
        return AddUpdateBulk(channels, (session, channel) -> AddUpdate(session, channel, null));
    }

    public boolean AddUpdateBulkUsers(List<YoutubeUser> users)
    {
        return AddUpdateBulk(users, (session, user) -> AddUpdate(session, user, null));
    }

    public boolean AddUpdateBulkChannelsFromViews(List<ChannelView> channels)
    {
        return AddUpdateBulk(channels, (session, channelView) ->
        {
            // First, look up the channel from the view
            var channel = session.find(YoutubeChannel.class,channelView.id);
            var channelOffline = new YoutubeChannelOffline();

            if (channel == null)
                channel = new  YoutubeChannel();

            channel.id =  channelView.id;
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

            return AddUpdate(session, channel, channelOffline);
        });
    }

    public boolean AddUpdateBulkVideosFromViews(List<VideoView> videos)
    {
        return AddUpdateBulk(videos, (session, videoView) ->
        {
            // First, look up the video from the view
            var video = session.find(YoutubeVideo.class, videoView.id);
            var videoOffline = new YoutubeVideoOffline();
            var videoExtension = new YoutubeVideoExtension();

            if (video == null)
                video = new YoutubeVideo();

            video.id =  videoView.id;
            video.title = videoView.title;
            video.owned = videoView.owned;
            video.imageURL = videoView.imageURL;
            video.subscribed = videoView.subscribed;
            video.dateModified = videoView.dateModified;
            video.dateCreated = videoView.dateCreated;
            video.dateDeleted = videoView.dateDeleted;
            video.dateDeletedOnline = videoView.dateDeletedOnline;

            videoOffline.videoId = videoView.id;
            videoOffline.note = videoView.note;
            videoOffline.unread = videoView.unread;
            videoOffline.important = videoView.important;
            videoOffline.suspicious = videoView.suspicious;
            videoOffline.malicious = videoView.malicious;

            videoExtension.videoId = videoView.id;
            videoExtension.categories = videoView.categories;
            videoExtension.commentCount = videoView.commentCount;
            videoExtension.descriptionFileName = videoView.descriptionFileName;
            videoExtension.duration = videoView.duration;
            videoExtension.formatExtension = videoView.formatExtension;
            videoExtension.formatId = videoView.formatId;
            videoExtension.formatName = videoView.formatName;
            videoExtension.formatsFileName = videoView.formatsFileName;
            videoExtension.fullTitle = videoView.fullTitle;
            videoExtension.isAudioOnlyDownload = videoView.isAudioOnlyDownload;
            videoExtension.isDownloaded = videoView.isDownloaded;
            videoExtension.isLive = videoView.isLive;
            videoExtension.likeCount = videoView.likeCount;
            videoExtension.liveStatus = videoView.liveStatus;
            videoExtension.mediaFileName = videoView.mediaFileName;
            videoExtension.subtitlesFileName = videoView.subtitlesFileName;
            videoExtension.tags = videoView.tags;
            videoExtension.viewCount = videoView.viewCount;
            videoExtension.wasLive = videoView.wasLive;

            video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

            return AddUpdate(session, video, videoExtension, videoOffline);
        });
    }

    private <T extends YoutubeArchiverEntityBase> boolean AddUpdate(T entity, BiFunction<Session, T, Boolean> addUpdater)
    {
        return ExecuteDB(session ->
        {
            // Session (begin)
            session.beginTransaction();

            // Must complete this transaction for the entity hierarchy to be
            // all together.
            var transactionResult = addUpdater.apply(session, entity);

            // Session (complete) (on failure:  clear the context)
            if (!transactionResult)
                session.clear();

            else
            {
                session.getTransaction().commit();
                session.clear();
            }

            return SessionResult.From(transactionResult,  SessionResultType.AddUpdate);
        });
    }

    /// (BULK INSERT) Sets entity data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    ///
    /// @param entities Entity to be persisted. This entity's updater will handle related entities
    /// @return True if the database execution was successful
    private <T extends YoutubeArchiverEntityBase> boolean AddUpdateBulk(List<T> entities, BiFunction<Session, T, Boolean> addUpdater)
    {
        return ExecuteDB(session ->
        {
             var result = new SessionResult();

             // Apply Entities to Session
             for (var entity : entities)
             {
                 // Session (begin)
                 session.beginTransaction();

                 // Must complete this transaction for the entity hierarchy to be
                 // all together.
                 var transactionResult = addUpdater.apply(session, entity);

                 result.AddResult(transactionResult, SessionResultType.Add);

                 // Session (complete) (on failure:  clear the context)
                 if (!transactionResult)
                     session.clear();

                 else
                 {
                     session.getTransaction().commit();
                     session.clear();
                 }
             }

             // -> Commit
             return result;
        });
    }

    private boolean AddUpdate(Session session,
                              YoutubeChannel channelData,
                              YoutubeChannelOffline channelOfflineData)
    {
        if (channelData == null)
            throw new IllegalArgumentException("Must have a valid YoutubeChannel for database insertion.");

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
        var channel = session.find(YoutubeChannel.class, channelData.id);

        var channelOffline = channelOfflineData != null ? session.find(YoutubeChannelOffline.class, channelOfflineData.id) :
                             Search(session, YoutubeChannelOffline.class, item -> item.channelId.equals(channelData.id));

        // Add
        if (channel == null)
        {
            if (channelOffline == null)
            {
                channelOffline = channelOfflineData != null ? YoutubeEntityMapper.Map(channelOfflineData) : new YoutubeChannelOffline();
                channelOffline.unread = true;
                channelOffline.channelId = channelData.id;
            }

            // Youtube Channel (map from data)
            channel = YoutubeEntityMapper.Map(channelData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

            // Validate -> Add
            return Add(session,channel,channelOffline);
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
            channelOffline = channelOfflineData != null ? YoutubeEntityMapper.Map(channelOfflineData) : new YoutubeChannelOffline(channelData.id);

            // Youtube Channel:  Modified
            channel.dateModified = Instant.now();

            // Youtube Channel Offline:  Unread
            channelOffline.unread = true;

            // Hash Value
            channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

            // Validate -> Add -> Update
            return Add(session, channelOffline) && Update(session, channel);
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
                return Update(session, channel, channelOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                              YoutubeChat chatData,
                              YoutubeChatOffline chatOfflineData)
    {
        if (chatData == null)
            throw new IllegalArgumentException("Must have a valid YoutubeChat entity for insertion");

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
        var chat = session.find(YoutubeChat.class, chatData.id);

        var chatOffline = chatOfflineData != null ? session.find(YoutubeChatOffline.class, chatOfflineData.id) :
                          Search(session, YoutubeChatOffline.class, item -> item.chatId.equals(chatData.id));

        // Add
        if (chat == null)
        {
            if (chatOffline == null)
            {
                chatOffline = chatOfflineData != null ? YoutubeEntityMapper.Map(chatOfflineData) : new YoutubeChatOffline();
                chatOffline.unread = true;
                chatOffline.chatId = chatData.id;
            }

            // Youtube Chat (map from data)
            chat = YoutubeEntityMapper.Map(chatData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            chat.hashValue = YoutubeEntityHashCalculator.CreateHashValue(chat, chatOffline);

            // Validate -> Add
            return Add(session,chat,chatOffline);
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
            chatOffline = chatOfflineData != null ? YoutubeEntityMapper.Map(chatOfflineData) : new YoutubeChatOffline(chatData.id);

            // Youtube Chat:  Modified
            chat.dateModified = Instant.now();

            // Youtube Chat Offline:  Unread
            chatOffline.unread = true;

            // Hash Value
            chat.hashValue = YoutubeEntityHashCalculator.CreateHashValue(chat, chatOffline);

            // Validate -> Add -> Update
            return Add(session, chatOffline) && Update(session, chat);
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
                return Update(session, chat, chatOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                              YoutubeUser userData,
                              YoutubeUserOffline userOfflineData)
    {
        if (userData == null)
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
        var user = session.find(YoutubeUser.class, userData.id);

        var userOffline = userOfflineData != null ? session.find(YoutubeUserOffline.class, userOfflineData.id) :
                           Search(session, YoutubeUserOffline.class, item -> item.userId.equals(userData.id));

        // Add
        if (user == null)
        {
            if (userOffline == null)
            {
                userOffline = userOfflineData != null ? YoutubeEntityMapper.Map(userOfflineData) : new YoutubeUserOffline();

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
            return Add(session, user, userOffline);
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
            userOffline = userOfflineData != null ? YoutubeEntityMapper.Map(userOfflineData) : new YoutubeUserOffline(userData.id);

            // Youtube User:  Modified
            user.dateModified = Instant.now();

            // Youtube User Offline:  Unread
            userOffline.unread = true;

            // Hash Value
            user.hashValue = YoutubeEntityHashCalculator.CreateHashValue(user, userOffline);

            // Validate -> Add -> Update
            return Add(session, userOffline) && Update(session, user);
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
                return Update(session, user, userOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                             YoutubeVideo videoData,
                             YoutubeVideoExtension videoExtensionData,
                             YoutubeVideoOffline videoOfflineData)
    {
        if (videoData == null)
            throw new IllegalArgumentException("Invalid YoutubeVideo data - must have a valid entity for database insertion");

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
        var video = session.find(YoutubeVideo.class, videoData.id);

        var videoExtension = videoExtensionData != null ? session.find(YoutubeVideoExtension.class, videoExtensionData.videoId) :
                             Search(session, YoutubeVideoExtension.class, item -> item.videoId.equals(videoData.id));

        var videoOffline = videoOfflineData != null ? session.find(YoutubeVideoOffline.class, videoOfflineData.id) :
                           Search(session, YoutubeVideoOffline.class, item -> item.videoId.equals(videoData.id));

        // Add
        if (video == null)
        {
            if (videoExtension == null)
            {
                videoExtension = videoExtensionData != null ? YoutubeEntityMapper.Map(videoExtensionData) : new YoutubeVideoExtension();
                videoExtension.videoId = videoData.id;
            }

            if (videoOffline == null)
            {
                videoOffline = videoOfflineData != null ? YoutubeEntityMapper.Map(videoOfflineData) : new YoutubeVideoOffline();

                // Youtube Video Offline:  Unread
                videoOffline.unread = true;
                videoOffline.videoId = videoData.id;
            }

            // Youtube Video (map from data)
            video = YoutubeEntityMapper.Map(videoData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

            // Validate -> Add
            return Add(session, video, videoOffline, videoExtension);
        }

        // Update: Improper Storage
        else if (videoExtension == null || videoOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Database entity/entities missing for YoutubeVideo. Creating default(s):  " + videoData.id)
                          .Publish();

            // Map Values: Scalars for the YoutubeVideo
            video = YoutubeEntityMapper.Map(videoData);

            // Youtube Video Extension: Map / Create
            videoExtension = videoExtensionData != null ? YoutubeEntityMapper.Map(videoExtensionData) : new YoutubeVideoExtension(videoData.id);

            // Youtube Video Offline: Map / Create
            videoOffline = videoOfflineData != null ? YoutubeEntityMapper.Map(videoOfflineData) : new YoutubeVideoOffline(videoData.id);

            // Youtube Video:  Modified
            video.dateModified = Instant.now();

            // Youtube Video Offline:  Unread
            videoOffline.unread = true;

            // Hash Value
            video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

            // Validate -> Add -> Update
            return Add(session, videoExtension, videoOffline) && Update(session, video);
        }

        // Update: Proper Storage
        else
        {
            var oldHashValue = video.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(videoData, videoExtensionData, videoOfflineData);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Update Existing
                video = YoutubeEntityMapper.Map(videoData);
                videoExtension = YoutubeEntityMapper.Map(videoExtensionData);
                videoOffline = YoutubeEntityMapper.Map(videoOfflineData);

                // Update Tracking
                video.dateModified = Instant.now();

                // Mark Unread
                videoOffline.unread = true;

                // Update Hash Value
                video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

                // Validate -> Update
                return Update(session, video, videoExtension, videoOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                              YoutubeComment commentData,
                              YoutubeCommentOffline commentOfflineData)
    {
        if (commentData == null)
            throw new IllegalArgumentException("Invalid YoutubeComment data - must have a valid entity for database insertion");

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

        // Database Check: YoutubeComment, YoutubeCommentOffline
        var comment = session.find(YoutubeComment.class, commentData.id);

        var commentOffline = commentOfflineData != null ? session.find(YoutubeCommentOffline.class, commentOfflineData.id) :
                             Search(session, YoutubeCommentOffline.class, item -> item.commentId.equals(commentData.id));

        // Add
        if (comment == null)
        {
            if (commentOffline == null)
            {
                commentOffline = commentOfflineData != null ? YoutubeEntityMapper.Map(commentOfflineData) : new YoutubeCommentOffline();

                // Youtube Video Offline:  Unread
                commentOffline.unread = true;
                commentOffline.commentId = commentData.id;
            }

            comment = YoutubeEntityMapper.Map(commentData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(comment, commentOffline);

            // Validate -> Add
            return Add(session, comment, commentOffline);
        }

        // Update:  Improper Storage
        else if (commentOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Offline entity missing for comment. Creating default:  " + commentData.GetId())
                          .Publish();

            // Map Values: Scalars for the YoutubeComment
            comment = YoutubeEntityMapper.Map(commentData);

            // Youtube Comment Offline: Map / Create
            commentOffline = commentOfflineData != null ? YoutubeEntityMapper.Map(commentOfflineData) : new YoutubeCommentOffline(commentData.id);

            // Youtube Comment:  Modified
            comment.dateModified = Instant.now();

            // Youtube Comment Offline:  Unread
            commentOffline.unread = true;

            // Hash Value
            comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(comment, commentOffline);

            // Validate -> Add -> Update
            return Add(session, commentOffline) && Update(session, comment);
        }

        // Update:  Proper Storage
        else
        {
            var oldHashValue = comment.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOffline);

            // -> Create Comment History
            if (!oldHashValue.equals(newHashValue))
            {
                // Create Historical Comment (valid defaults are set for TrackedEntity)
                var historicalComment = new YoutubeCommentHistorical();

                // -> ID is consistent for the hierarchy
                historicalComment.commentId = comment.id;

                // -> Map properties from current comment
                historicalComment.text = comment.text;

                // Add:  YoutubeCommentHistorical
                var addResult = Add(session, historicalComment);

                // Map Values: Scalars for the YoutubeComment
                comment = YoutubeEntityMapper.Map(commentData);
                commentOffline = YoutubeEntityMapper.Map(commentOfflineData);

                // Youtube Comment:  Modified
                comment.dateModified = Instant.now();

                // Youtube Comment Offline:  Unread
                commentOffline.unread = true;

                // Hash Value
                comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOffline);

                // Validate -> Update (also, the historical comment last)
                return addResult && Update(session, comment, commentOffline);
            }
            else
                return true;
        }
    }

    private <T extends YoutubeArchiverEntityBase> T Search(Session session, Class<T> type, Predicate<T> predicate)
    {
        // Hibernate does not automatically load entities
        // when they're needed. We're going to have to do it
        // manually...No need to create non-native query, it
        // will just take more time to manage memory! (likely)
        //
        var entities = session.createNativeQuery(String.format("SELECT * FROM %1s", type.getSimpleName()), type).getResultList();

        return entities.stream()
                       .filter(predicate)
                       .findFirst()
                       .orElse(null);

        // *** THIS CODE FAILS!
//        return session.getManagedEntities(type)
//                      .stream()
//                      .filter(predicate)
//                      .findFirst()
//                      .orElse(null);
    }

    private boolean Add(Session session, YoutubeArchiverEntityBase...entities)
    {
        if (Validate(entities))
        {
            for (YoutubeArchiverEntityBase entity : entities)
            {
                ApplicationLog.Database()
                              .Trace("Adding %1s entity to database:  %2s")
                              .FormatWith(entity.getClass()
                                                .getName(), entity.GetId())
                              .Publish();
                session.persist(entity);
            }

            return true;
        }

        return false;
    }

    private boolean Update(Session session, YoutubeArchiverEntityBase...entities)
    {
        if (Validate(entities))
        {
            for (YoutubeArchiverEntityBase entity : entities)
            {
                ApplicationLog.Database()
                              .Trace("Updating %1s entity:  %2s")
                              .FormatWith(entity.getClass()
                                                .getName(), entity.GetId())
                              .Publish();
                session.merge(entity);
            }
            return true;
        }

        return false;
    }

    private boolean Validate(YoutubeArchiverEntityBase...entities)
    {
        var validator = new YoutubeEntityValidator();

        for (YoutubeArchiverEntityBase entity : entities)
        {
            if (!validator.Validate(entity))
            {
                ApplicationLog.Database()
                              .Error("Entity validation error:  " + validator.GetLastValidationMessage())
                              .Publish();
                return false;
            }
        }

        return true;
    }

    /// Executes Session database code - opening session and passing it back to the calling code.
    /// The Session object may run multiple transactions; but must return a value of whether there
    /// have been changes to the database
    ///
    /// @param callback Runs the user code for the session; and returns a result object.
    /// @return Result object stating how to handle notifications; and cleanup.
    private boolean ExecuteDB(Function<Session, SessionResult> callback)
    {
        // Create SessionFactory and auto-close with try-with-resources.
        try
        {
            // Open / Retrieve Session Factory
            var factory = OpenDB();

            if (factory == null)
            {
                ApplicationLog.Database()
                              .Error("Database connection error! Please check application configuration")
                              .Publish();
                return false;
            }

            var session = factory.openSession();

            if (!session.isOpen())
            {
                ApplicationLog.Database()
                              .Info("Database session open failed:  " + session.toString())
                              .Publish();
                return false;
            }

            // Execute User Code
            var result = callback.apply(session);

            // Update(s)
            if (result.GetChangesMade())
            {
                // Event Aggregator:  Update any listeners
                if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                    EventAggregator.GetEvent(DatabaseChangedEvent.class)
                                   .Publish(new DatabaseChangedEventData(result));
            }

            return result.GetResult();
        }
        catch (Exception e)
        {
            ApplicationLog.Database()
                          .Error(e.getMessage(), e)
                          .Publish();
            return false;
        }
    }

    private SessionFactory OpenDB() throws Exception
    {
        // Session Factory
        if (sessionFactory != null)
            return sessionFactory;

        // Configuration:  Some parts are in hibernate.cfg.xml. The other parts that depend on
        //                 user settings are applied here.
        //
        var configuration = new org.hibernate.cfg.Configuration();

        try
        {
            // Format:  Host, Port, Database
            var jdbcUrlFormat = "jdbc:mariadb://%1s:%2d/%3s";

            configuration.setJdbcUrl(String.format(jdbcUrlFormat, this.configuration.databaseHost, this.configuration.databasePort, "YoutubeArchiver"));
            configuration.setCredentials(this.configuration.databaseUser, this.configuration.databasePassword);

            // See persistence.xml
            var properties = new Properties();

            //properties.setProperty("hibernate.connection.provider_class", "org.hibernate.c3p0.internal.C3P0ConnectionProvider");
            //properties.setProperty("hibernate.hbm2ddl.auto", "update");
            //properties.setProperty("hibernate.show_sql", "true");
            //properties.setProperty("hibernate.format_sql", "true");

            configuration.addProperties(properties);

            // ORM Classes (31 classes + views)
            configuration.addAnnotatedClass(ChannelGroupMap.class);
            configuration.addAnnotatedClass(ChannelView.class);
            configuration.addAnnotatedClass(ChatGroupMap.class);
            configuration.addAnnotatedClass(CommentGroupMap.class);
            configuration.addAnnotatedClass(CommentView.class);
            configuration.addAnnotatedClass(EntityGroup.class);
            configuration.addAnnotatedClass(EntityGroupType.class);
            configuration.addAnnotatedClass(GroupView.class);
            configuration.addAnnotatedClass(Language.class);
            configuration.addAnnotatedClass(LiveChatView.class);
            configuration.addAnnotatedClass(SearchFilter.class);
            configuration.addAnnotatedClass(ServiceRunnerChannel.class);
            configuration.addAnnotatedClass(ServiceRunnerVideo.class);
            configuration.addAnnotatedClass(UserGroupMap.class);
            configuration.addAnnotatedClass(UserView.class);
            configuration.addAnnotatedClass(VideoGroupMap.class);
            configuration.addAnnotatedClass(VideoView.class);
            configuration.addAnnotatedClass(YoutubeArchiverDiskSpace.class);
            configuration.addAnnotatedClass(YoutubeChannel.class);
            configuration.addAnnotatedClass(YoutubeChannelOffline.class);
            configuration.addAnnotatedClass(YoutubeChat.class);
            configuration.addAnnotatedClass(YoutubeChatOffline.class);
            configuration.addAnnotatedClass(YoutubeComment.class);
            configuration.addAnnotatedClass(YoutubeCommentHistorical.class);
            configuration.addAnnotatedClass(YoutubeCommentOffline.class);
            configuration.addAnnotatedClass(YoutubeUser.class);
            configuration.addAnnotatedClass(YoutubeUserChannelMap.class);
            configuration.addAnnotatedClass(YoutubeUserOffline.class);
            configuration.addAnnotatedClass(YoutubeVideo.class);
            configuration.addAnnotatedClass(YoutubeVideoExtension.class);
            configuration.addAnnotatedClass(YoutubeVideoOffline.class);

            sessionFactory = configuration.buildSessionFactory();
        }
        catch (Exception e)
        {
            ApplicationLog.Database()
                          .Error("Error configuring database connection", e)
                          .Publish();
            return null;
        }

        return sessionFactory;
    }

    /**
     * Closes this resource, relinquishing any underlying resources.
     * This method is invoked automatically on objects managed by the
     * {@code try}-with-resources statement.
     *
     * @throws Exception if this resource cannot be closed
     * @apiNote While this interface method is declared to throw {@code
     * Exception}, implementers are <em>strongly</em> encouraged to
     * declare concrete implementations of the {@code close} method to
     * throw more specific exceptions, or to throw no exception at all
     * if the close operation cannot fail.
     *
     * <p> Cases where the close operation may fail require careful
     * attention by implementers. It is strongly advised to relinquish
     * the underlying resources and to internally <em>mark</em> the
     * resource as closed, prior to throwing the exception. The {@code
     * close} method is unlikely to be invoked more than once and so
     * this ensures that the resources are released in a timely manner.
     * Furthermore it reduces problems that could arise when the resource
     * wraps, or is wrapped, by another resource.
     *
     * <p><em>Implementers of this interface are also strongly advised
     * to not have the {@code close} method throw {@link
     * InterruptedException}.</em>
     * <p>
     * This exception interacts with a thread's interrupted status,
     * and runtime misbehavior is likely to occur if an {@code
     * InterruptedException} is {@linkplain Throwable#addSuppressed
     * suppressed}.
     * <p>
     * More generally, if it would cause problems for an
     * exception to be suppressed, the {@code AutoCloseable.close}
     * method should not throw it.
     *
     * <p>Note that unlike the {@link Closeable#close close}
     * method of {@link Closeable}, this {@code close} method
     * is <em>not</em> required to be idempotent.  In other words,
     * calling this {@code close} method more than once may have some
     * visible side effect, unlike {@code Closeable.close} which is
     * required to have no effect if called more than once.
     * <p>
     * However, implementers of this interface are strongly encouraged
     * to make their {@code close} methods idempotent.
     */
    @Override
    public void close() throws Exception
    {
        // This method could be used instead of the individual try / catch blocks
        // But, we'd have to refactor the component. It's probably fine to do.

        // Nothing to do (refactor if wanted)
    }
}
