package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.DatabaseChangedEventData;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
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
import java.util.concurrent.atomic.AtomicInteger;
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

    public <T extends YoutubeArchiverEntityBase> EntityPagedResult<T> GetEntitiesPaged(Class<T> type, String where,
                                                                                       int pageNumber, int pageSize)
    {
        if (pageNumber < 1 || pageSize <= 0)
            throw new IllegalArgumentException("Illegal page number or page size");

        var result = new AtomicReference<List<T>>();
        var count = new AtomicInteger();
        var searchCount = new AtomicInteger();

        if (ExecuteDB(session ->
        {
              session.beginTransaction();

              var limit = pageSize;
              var offset = (pageNumber - 1) * pageSize;
              var query = where != null ? String.format("SELECT * FROM %1s WHERE %2s LIMIT %3d OFFSET %4d",
                                                        type.getSimpleName(), where, limit, offset) :
                          String.format("SELECT * FROM %1s LIMIT %2d OFFSET %3d", type.getSimpleName(),
                                        limit, offset);

              var countQuery = String.format("SELECT COUNT(*) FROM %1s;", type.getSimpleName());
              var searchCountQuery = where != null ? String.format("SELECT COUNT(*) FROM %1s WHERE %2s",
                                                                   type.getSimpleName(), where) :
                                     countQuery;

              // SQL Logging
              ApplicationLog.Database()
                            .Trace(query)
                            .Publish();
              ApplicationLog.Database()
                            .Trace(countQuery)
                            .Publish();
              ApplicationLog.Database()
                            .Trace(searchCountQuery)
                            .Publish();

              // Table Page Result
              var collection = session.createNativeQuery(query, type)
                                      .getResultList();

              // Count Result
              var countResult = session.createNativeQuery(countQuery)
                                       .getSingleResult();

              // Search Count Result
              var searchCountResult = where != null ? session.createNativeQuery(searchCountQuery)
                                                             .getSingleResult() : countResult;

              result.set(collection);
              count.set(((Number) countResult).intValue());
              searchCount.set(((Number) searchCountResult).intValue());

              session.clear();
              session.close();

              return SessionResult.From(collection != null, SessionResultType.Select);
        }))
        {
            return new EntityPagedResult<>(result.get(),
                                           count.get(),
                                           searchCount.get(),
                                           Math.ceilDiv(searchCount.get(), pageSize),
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

    /// Returns entity with primary key specified by a String
    ///
    /// @param type        Type of entity
    /// @param whereClause String where clase (omitting the WHERE)
    /// @param <T>         Type of entity
    /// @return Loaded entity
    public <T extends YoutubeArchiverEntityBase> T GetEntityWhere(Class<T> type, String whereClause)
    {
        var result = new AtomicReference<T>();

        if (ExecuteDB(session ->
                      {
                          var sql = String.format("SELECT * FROM %1s WHERE %2s", type.getSimpleName(), whereClause);
                          var query = session.createNativeQuery(sql);

                          T entity = null;

                          if (query.getFetchSize() != null && query.getFetchSize() > 0)
                          {
                              entity = (T) query.getResultList()
                                                .get(0);
                              result.set(entity);
                          }

                          session.clear();
                          session.close();

                          return SessionResult.From(entity != null, SessionResultType.Select);
                      }))
            return result.get();

        return null;
    }

    public <T extends YoutubeArchiverEntityBase> int GetEntityCount(Class<T> type)
    {
        var result = new AtomicInteger(0);

        if (ExecuteDB(session ->
                      {
                          var count = session.createNativeQuery(
                                                     String.format("SELECT COUNT(*) FROM %1s;", type.getSimpleName()))
                                             .getSingleResult();

                          result.set(((Number) count).intValue());

                          session.clear();
                          session.close();

                          return SessionResult.From(true, SessionResultType.Select);
                      }))
            return result.get();

        return 0;
    }

    public <T extends YoutubeArchiverEntityBase> int GetEntityCountWhere(Class<T> type, String whereClause)
    {
        var result = new AtomicInteger(0);

        if (ExecuteDB(session ->
        {
            var query = String.format("SELECT COUNT(*) FROM %1s WHERE %2s;", type.getSimpleName(),
                                    whereClause);
            var count = session.createNativeQuery(query)
                             .getSingleResult();

            result.set(((Number) count).intValue());

            session.clear();
            session.close();

            return SessionResult.From(true, SessionResultType.Select);
        }))
            return result.get();

        return 0;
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
        return ExecuteDB(session ->
        {
            var result = AddUpdate(session, video, videoExtension, videoOffline);

            return SessionResult.From(result,  SessionResultType.AddUpdate);
        });
    }

    public boolean AddUpdate(YoutubeVideo video)
    {
        return ExecuteDB(session ->
        {
            var result = AddUpdate(session, video, null, null);

            return SessionResult.From(result,  SessionResultType.AddUpdate);
        });
    }
    public boolean AddUpdate(YoutubeComment comment)
    {
        return ExecuteDB(session ->
        {
            var result = AddUpdate(session, comment, null);

            return SessionResult.From(result,  SessionResultType.AddUpdate);
        });
    }

    public boolean AddUpdate(YoutubeChat chat)
    {
        return ExecuteDB(session ->
        {
             var result = AddUpdate(session, chat, null);

             return SessionResult.From(result,  SessionResultType.AddUpdate);
        });
    }

    public boolean AddUpdate(YoutubeUser user)
    {
        return ExecuteDB(session ->
        {
            var result = AddUpdate(session, user, null);

            return SessionResult.From(result,  SessionResultType.AddUpdate);
        });
    }

    public boolean AddUpdate(YoutubeChannel channel)
    {
        return ExecuteDB(session ->
        {
            var result = AddUpdate(session, channel, null);

            return SessionResult.From(result,  SessionResultType.AddUpdate);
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
        // Validation:  Primary entity MUST BE VALID! The other related entities may be null.
        //
        if (!Validate(channelData))
            return false;

        var channel = session.find(channelData.getClass(), channelData.id);

        // Add
        if (channel == null)
        {
            var channelOffline = channelOfflineData != null ? session.find(YoutubeChannelOffline.class, channelOfflineData.id) : null;

            if (channelOffline == null)
            {
                channelOffline = channelOfflineData != null ? YoutubeEntityMapper.Map(channelOfflineData) : new YoutubeChannelOffline();
                channelOffline.unread = true;
                channelOffline.channelId = channelData.id;
            }

            // Youtube Video (map from data)
            channel = YoutubeEntityMapper.Map(channelData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            channel.hashValue = YoutubeEntityHashCalculator.CreateHashValue(channel, channelOffline);

            return Add(session,channel) &&
                   Add(session,channelOffline);
        }

        // Update
        else
        {
            var channelOffline = channelOfflineData != null ? session.find(YoutubeChannelOffline.class, channelOfflineData.id) :
                                 Search(session,YoutubeChannelOffline.class, item -> item.channelId.equals(channelData.id));

            if (channelOffline == null)
            {
                ApplicationLog.Database()
                              .Error("Youtube Channel Offline missing for entity:  " + channel.GetId())
                              .Publish();
                throw new RuntimeException("Youtube Channel Offline missing for entity: " + channel.GetId());
            }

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

                // Update (also validates)
                return Update(session, channel) &&
                        Update(session, channelOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                              YoutubeChat chatData,
                              YoutubeChatOffline chatOfflineData)
    {
        // Validate
        if (!Validate(chatData))
            return false;

        var chat = session.find(chatData.getClass(), chatData.id);

        // Add
        if (chat == null)
        {
            var chatOffline = chatOfflineData != null ? session.find(YoutubeChatOffline.class, chatOfflineData.id) : null;

            if (chatOffline == null)
            {
                chatOffline = chatOfflineData != null ? YoutubeEntityMapper.Map(chatOfflineData) : new YoutubeChatOffline();
                chatOffline.unread = true;
                chatOffline.chatId = chatData.id;
            }

            // Youtube Video (map from data)
            chat = YoutubeEntityMapper.Map(chatData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            chat.hashValue = YoutubeEntityHashCalculator.CreateHashValue(chat, chatOffline);

            return Add(session,chat) &&
                   Add(session,chatOffline);
        }

        // Update
        else
        {
            var chatOffline = chatOfflineData != null ? session.find(YoutubeChatOffline.class, chatOfflineData.id) :
                              Search(session,YoutubeChatOffline.class, item -> item.chatId.equals(chatData.id));

            if (chatOffline == null)
            {
                ApplicationLog.Database()
                              .Error("Youtube Chat Offline missing for entity:  " + chat.GetId())
                              .Publish();
                throw new RuntimeException("Youtube Chat Offline missing for entity: " + chat.GetId());
            }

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

                // Update (also validates)
                return Update(session, chat) &&
                        Update(session, chatOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                              YoutubeUser userData,
                              YoutubeUserOffline userOfflineData)
    {
        // Validate
        if (!Validate(userData))
            return false;

        var user = session.find(userData.getClass(), userData.id);

        // Add
        if (user == null)
        {
            var userOffline = userOfflineData != null ? session.find(YoutubeUserOffline.class, userOfflineData.id) : null;

            if (userOffline == null)
            {
                userOffline = userOfflineData != null ? YoutubeEntityMapper.Map(userOfflineData) : new YoutubeUserOffline();

                // Youtube Video Offline:  Unread
                userOffline.unread = true;
                userOffline.userId = userData.id;
            }

            // Youtube Video (map from data)
            user = YoutubeEntityMapper.Map(userData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            user.hashValue = YoutubeEntityHashCalculator.CreateHashValue(user, userOffline);

            // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
            return Add(session, user) &&
                    Add(session, userOffline);
        }

        // Update
        else
        {
            var userOffline = userOfflineData != null ? session.find(YoutubeUserOffline.class, userOfflineData.id) :
                              Search(session, YoutubeUserOffline.class, item -> item.userId.equals(userData.id));

            if (userOffline == null)
            {
                ApplicationLog.Database()
                              .Error("Youtube User Offline missing for entity:  " + user.GetId())
                              .Publish();
                throw new RuntimeException("Youtube User Offline missing for entity: " + user.GetId());
            }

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

                // Update (also validates)
                return Update(session, user) &&
                       Update(session, userOffline);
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
        // Validate
        if (!Validate(videoData))
            return false;

        var video = session.find(videoData.getClass(), videoData.id);

        // Add
        if (video == null)
        {
            var videoExtension = videoExtensionData != null ? session.find(YoutubeVideoExtension.class, videoExtensionData.videoId) : null;
            var videoOffline = videoOfflineData != null ? session.find(YoutubeVideoOffline.class, videoOfflineData.id) : null;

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

            return Add(session, video) &&
                    Add(session,videoOffline) &&
                    Add(session, videoExtension);
        }

        // Update
        else
        {
            var videoExtension = videoExtensionData != null ? session.find(YoutubeVideoExtension.class, videoExtensionData.videoId) :
                                 Search(session, YoutubeVideoExtension.class, item -> item.videoId.equals(videoData.id));

            var videoOffline = videoOfflineData != null ? session.find(YoutubeVideoOffline.class, videoOfflineData.id) :
                               Search(session, YoutubeVideoOffline.class, item -> item.videoId.equals(videoData.id));

            if (videoExtension == null)
            {
                ApplicationLog.Database()
                              .Error("Youtube Video Extension missing for entity:  " + video.GetId())
                              .Publish();
                throw new RuntimeException("Youtube Video Extension missing for entity: " + video.GetId());
            }
            if (videoOffline == null)
            {
                ApplicationLog.Database()
                              .Error("Youtube Video Offline missing for entity:  " + video.GetId())
                              .Publish();
                throw new RuntimeException("Youtube Video Offline missing for entity: " + video.GetId());
            }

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

                // Update (also validates)
                return Update(session, video) &&
                        Update(session, videoExtension) &&
                        Update(session, videoOffline);
            }
            else
                return true;
        }
    }

    private boolean AddUpdate(Session session,
                              YoutubeComment commentData,
                              YoutubeCommentOffline commentOfflineData)
    {
        // Validate
        if (!Validate(commentData) || !Validate(commentOfflineData))
            return false;

        var comment = session.find(YoutubeComment.class, commentData.id);

        // Add
        if (comment == null)
        {
            var commentOffline = commentOfflineData != null ? session.find(YoutubeCommentOffline.class, commentOfflineData.id) : null;

            if (commentOffline == null)
            {
                commentOffline = commentOfflineData != null ? YoutubeEntityMapper.Map(commentOfflineData) : new YoutubeCommentOffline();

                // Youtube Video Offline:  Unread
                commentOffline.unread = true;
                commentOffline.commentId = commentData.id;
            }

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            commentData.hashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOffline);

            // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
            return Add(session, commentData) &&
                   Add(session, commentOffline);
        }

        // Update
        else
        {
            var commentOffline = commentOfflineData != null ? session.find(YoutubeCommentOffline.class, commentOfflineData.id) :
                                 Search(session, YoutubeCommentOffline.class, item -> item.commentId.equals(commentData.id));

            if (commentOffline == null)
            {
                ApplicationLog.Database()
                              .Error("Offline entity missing for comment:  " + commentData.GetId())
                              .Publish();
                throw new RuntimeException("Offline entity missing for comment: " + commentData.GetId());
            }

            // Tracked Entity:  Compare hash values
            var oldHashValue = comment.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOfflineData);

            // -> Create Comment History
            if (!oldHashValue.equals(newHashValue))
            {
                // Create Historical Comment (valid defaults are set for TrackedEntity)
                var historicalComment = new YoutubeCommentHistorical();

                // -> ID is consistent for the hierarchy
                historicalComment.commentId = comment.id;

                // -> Map properties from current comment
                historicalComment.text = comment.text;

                // Persist Comment History
                var result = Add(session, historicalComment);

                if (!result)
                    return false;

                // Map Values: Scalars for the YoutubeComment
                comment = YoutubeEntityMapper.Map(commentData);
                commentOffline = YoutubeEntityMapper.Map(commentOfflineData);

                // Youtube Comment:  Modified
                comment.dateModified = Instant.now();

                // Youtube Comment Offline:  Unread
                commentOffline.unread = true;

                // Hash Value
                comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOffline);

                // Update (also Validates)
                return Update(session, comment) &&
                       Update(session, commentOffline);
            }
            else
                return true;
        }
    }

    private <T extends YoutubeArchiverEntityBase> T Search(Session session, Class<T> type, Predicate<T> predicate)
    {
        return session.getManagedEntities(type)
                      .stream()
                      .filter(predicate)
                      .findFirst()
                      .orElse(null);
    }

    private boolean Add(Session session, YoutubeArchiverEntityBase entity)
    {
        if (Validate(entity))
        {
            ApplicationLog.Database()
                          .Trace("Adding %1s entity to database:  %2s")
                          .FormatWith(entity.getClass()
                                            .getName(), entity.GetId())
                          .Publish();
            session.persist(entity);
            return true;
        }

        return false;
    }

    private boolean Update(Session session, YoutubeArchiverEntityBase entity)
    {
        if (Validate(entity))
        {
            ApplicationLog.Database()
                          .Trace("Updating %1s entity:  %2s")
                          .FormatWith(entity.getClass()
                                            .getName(), entity.GetId())
                          .Publish();
            session.merge(entity);
            return true;
        }

        return false;
    }

    private boolean Validate(YoutubeArchiverEntityBase entity)
    {
        var validator = new YoutubeEntityValidator();

        if (!validator.Validate(entity))
        {
            ApplicationLog.Database()
                          .Error("Entity validation error:  " + validator.GetLastValidationMessage())
                          .Publish();
            return false;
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

            configuration.setJdbcUrl(
                    String.format(jdbcUrlFormat, this.configuration.databaseHost, this.configuration.databasePort,
                                  "YoutubeArchiver"));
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
            configuration.addAnnotatedClass(ServiceRunnerLog.class);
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
