package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.DatabaseChangedEventData;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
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
import java.util.function.Function;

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

    /// Sets comment data to the database:  1) Existing comments will be checked for any
    /// changes to data. Historical comments will be created if there are changes + the
    /// caller's approval. 2) New comments will be persisted based on normal primary key
    /// checks.
    ///
    /// @param commentData Comment data to persist to the database
    /// @return True if the database execution was successful
    public boolean AddUpdateComment(YoutubeComment commentData)
    {
        return AddUpdateCommentBulk(List.of(commentData));
    }

    /// (BULK INSERT) Sets comment data to the database:  1) Existing comments will be checked for any
    /// changes to data. Historical comments will be created if there are changes + the
    /// caller's approval. 2) New comments will be persisted based on normal primary key
    /// checks.
    ///
    /// @param commentData Comment data to persist to the database
    /// @return True if the database execution was successful
    public boolean AddUpdateCommentBulk(List<YoutubeComment> commentData)
    {
        return ExecuteDB(session ->
                         {
                             var result = new SessionResult();

                             // Apply Entities to Session
                             for (var entity : commentData)
                             {
                                 // Session (begin)
                                 session.beginTransaction();

                                 // Must complete this transaction for the entity hierarchy to be
                                 // all together.
                                 var transactionResult = AddUpdateCommentImpl(session, entity);

                                 result.AddResult(transactionResult, SessionResultType.Add);

                                 // Session (complete) (on failure:  clear the context)
                                 if (!transactionResult)
                                     session.clear();

                                 else
                                 {
                                     session.getTransaction()
                                            .commit();
                                     session.clear();
                                 }
                             }

                             session.close();

                             return result;
                         });
    }

    /// Sets entity data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    ///
    /// @param entity Entity to be persisted (must inherit the hashedValue field)
    /// @return True if the database execution was successful
    public boolean AddUpdateTrackedEntity(YoutubeArchiverEntityBase entity)
    {
        return AddUpdateTrackedEntityBulk(List.of(entity));
    }

    /// (BULK INSERT) Sets entity data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    ///
    /// @param entities Entity to be persisted (must inherit the hashedValue field)
    /// @return True if the database execution was successful
    public boolean AddUpdateTrackedEntityBulk(List<YoutubeArchiverEntityBase> entities)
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
                                 var transactionResult = AddUpdateTrackedEntityImpl(session, entity);

                                 result.AddResult(transactionResult, SessionResultType.Add);

                                 // Session (complete) (on failure:  clear the context)
                                 if (!transactionResult)
                                     session.clear();

                                 else
                                 {
                                     session.getTransaction()
                                            .commit();
                                     session.clear();
                                 }
                             }

                             // -> Commit
                             return result;
                         });
    }

    /// (BULK INSERT) Sets entities data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    ///
    /// @param entities Entity to be persisted (must inherit the hashedValue field)
    /// @return True if the database execution was successful
    public <T extends YoutubeArchiverEntityBase> boolean AddUpdateOnlineEntityBulk(List<T> entities)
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
                                 var transactionResult = AddUpdateOnlineEntityImpl(session, entity);

                                 result.AddResult(transactionResult, SessionResultType.Add);

                                 // Session (complete) (on failure:  clear the context)
                                 if (!transactionResult)
                                     session.clear();

                                 else
                                 {
                                     session.getTransaction()
                                            .commit();
                                     session.clear();
                                 }
                             }

                             session.close();

                             return result;
                         });
    }

    /// Sets entity data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    ///
    /// @param entity Entity to be persisted (must inherit the hashedValue field)
    /// @return True if the database execution was successful
    public boolean AddUpdateOnlineEntity(YoutubeArchiverEntityBase entity)
    {
        return ExecuteDB(session ->
        {
             var result = new SessionResult();

             // Session (begin)
             session.beginTransaction();

             result.AddResult(AddUpdateOnlineEntityImpl(session, entity), SessionResultType.Add);

             // Session (complete) (on failure:  clear the context)
             if (!result.GetResult())
                 session.clear();

             else
             {
                 session.getTransaction()
                        .commit();
                 session.clear();
             }

             session.close();

             return result;
        });
    }

    public <T extends YoutubeArchiverEntityBase> boolean AddUpdate(T entity)
    {
        if (YoutubeEntityMapper.IsTrackedEntity(entity.getClass()))
            throw new IllegalArgumentException(
                    "Trying to Add/Update an entity that has hash value tracking. Please use AddUpdateTrackedEntity()");

        if (YoutubeEntityMapper.IsOnlineEntity(entity.getClass()))
            throw new IllegalArgumentException(
                    "Trying to Add/Update an entity that has hash value tracking and is classified as online. Please use AddUpdateOnlineEntity()");

        // Validation
        if (!Validate(entity))
            return false;

        return ExecuteDB(session ->
        {
         var existing = session.find(entity.getClass(), entity.GetId());
         var result = new SessionResult();

         // Session (begin)
         session.beginTransaction();

         // Add
         if (existing == null)
             result.AddResult(Add(session, entity), SessionResultType.Add);

             // Update
         else
         {
             // Map properties to new entity
             existing = YoutubeEntityMapper.Map(entity);

             // Merge
             result.AddResult(Update(session, existing), SessionResultType.Update);
         }

         // Session (complete) (on failure:  clear the context)
         if (!result.GetResult())
             session.clear();

         else
         {
             session.getTransaction()
                    .commit();
             session.clear();
         }

         session.close();

         return result;
        });
    }

    private boolean AddUpdateTrackedEntityImpl(Session session, YoutubeArchiverEntityBase entity)
    {
        if (!YoutubeEntityMapper.IsTrackedEntity(entity.getClass()) ||
                YoutubeEntityMapper.IsOnlineEntity(entity.getClass()))
            throw new IllegalArgumentException(
                    "Trying to Add/Update as a TrackedEntity or OnlineEntity. Please use the appropriate method.");

        if (YoutubeComment.class.isAssignableFrom(entity.getClass()))
            throw new IllegalArgumentException(
                    "Trying to Add/Update a comment using generic method. Please use AddUpdateComment() to track historical data");

        // Validate
        if (!Validate(entity))
            return false;

        var existing = session.find(entity.getClass(), entity.GetId());

        // Add
        if (existing == null)
        {
            // Constructors carry valid defaults
            var trackedEntity = new TrackedEntity(entity.GetId());

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            trackedEntity.hashValue = YoutubeEntityHashCalculator.CreateHashValue(entity);

            // Table Hierarchy: Tracked Entity <- Entity X
            return Add(session, trackedEntity) &&
                    Add(session, entity);
        }

        // Update
        else
        {
            // Tracked Entity
            var trackedEntity = session.find(TrackedEntity.class, existing.GetId());

            if (trackedEntity == null)
            {
                ApplicationLog.Database()
                              .Error("TrackedEntity missing for comment:  " + existing.GetId())
                              .Publish();
                throw new RuntimeException("TrackedEntity missing for comment: " + existing.GetId());
            }

            var oldHashValue = trackedEntity.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(entity);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Maps through the table hierarchy
                existing = YoutubeEntityMapper.Map(entity);

                // Tracked Entity: Update tracking information
                trackedEntity.hashValue = newHashValue;
                trackedEntity.dateModified = Instant.now();

                // Table Hierarchy: Tracked Entity <- Entity X
                return Update(session, trackedEntity) &&
                        Update(session, existing);
            }
            else
                return true;
        }
    }

    private boolean AddUpdateOnlineEntityImpl(Session session, YoutubeArchiverEntityBase entity)
    {
        if (!YoutubeEntityMapper.IsOnlineEntity(entity.getClass()))
            throw new IllegalArgumentException(
                    "Trying to Add/Update non-OnlineEntity using AddUpdateOnlineEntity(). Please use appropriate method.");

        if (YoutubeComment.class.isAssignableFrom(entity.getClass()))
            throw new IllegalArgumentException(
                    "Trying to Add/Update an comment using generic method. Please use AddUpdateComment() to track historical data");

        // Validate
        if (!Validate(entity))
            return false;

        var existing = session.find(entity.getClass(), entity.GetId());

        // Add
        if (existing == null)
        {
            // PROBLEM!!!  The transaction isn't (always) persisting all entities involved. There is
            //             either some database relational problem in the persistence configuration, or
            //             some other bug.
            //
            // Reproduce:  https://www.youtube.com/watch?v=AITFSnTJhA0  (Get Channel)
            //
            //             Fails to insert YoutubeUser @ItchyBoots; but manages to insert its base
            //             table rows:  OnlineEntity, and TrackedEntity.
            //

            var addResult = true;
            var trackedEntity = session.find(TrackedEntity.class, entity.GetId());
            var onlineEntity = session.find(OnlineEntity.class, entity.GetId());

            // Constructors carry valid defaults
            if (trackedEntity == null)
            {
                trackedEntity = new TrackedEntity(entity.GetId());

                // Hash Value:  This carries the relevant information about what values we're tracking
                //              for "what constitutes modification" of the entity
                trackedEntity.hashValue = YoutubeEntityHashCalculator.CreateHashValue(entity);

                addResult &= Add(session, trackedEntity);
            }

            if (onlineEntity == null)
            {
                onlineEntity = new OnlineEntity(entity.GetId());

                // Online Entity:  Mark Unread
                onlineEntity.unread = true;

                addResult &= Add(session, onlineEntity);
            }

            // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
            return addResult && Add(session, entity);
        }

        // Update
        else
        {
            // Tracked Entity
            var trackedEntity = session.find(TrackedEntity.class, existing.GetId());
            var onlineEntity = session.find(OnlineEntity.class, existing.GetId());

            if (trackedEntity == null)
            {
                ApplicationLog.Database()
                              .Error("TrackedEntity missing for entity:  " + existing.GetId())
                              .Publish();
                throw new RuntimeException("TrackedEntity missing for entity: " + existing.GetId());
            }
            if (onlineEntity == null)
            {
                ApplicationLog.Database()
                              .Error("OnlineEntity missing for entity:  " + existing.GetId())
                              .Publish();
                throw new RuntimeException("OnlineEntity missing for entity: " + existing.GetId());
            }

            var oldHashValue = trackedEntity.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(entity);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Maps through the table hierarchy
                existing = YoutubeEntityMapper.Map(entity);

                // Tracked Entity: Update tracking information
                trackedEntity.hashValue = newHashValue;
                trackedEntity.dateModified = Instant.now();

                // Online Entity:  Mark Unread
                onlineEntity.unread = true;

                // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                return Update(session, trackedEntity) &&
                        Update(session, onlineEntity) &&
                        Update(session, existing);
            }
            else
                return true;
        }
    }

    private boolean AddUpdateCommentImpl(Session session, YoutubeComment commentData)
    {
        var entityValidator = new YoutubeEntityValidator();

        // Validate
        if (!Validate(commentData))
            return false;

        var comment = session.find(YoutubeComment.class, commentData.GetId());

        // Add
        if (comment == null)
        {
            // Constructors carry valid defaults
            var trackedEntity = new TrackedEntity(commentData.GetId());
            var onlineEntity = new OnlineEntity(commentData.GetId());

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            trackedEntity.hashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData);

            // Online Entity:  Mark Unread
            onlineEntity.unread = true;

            // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
            return Add(session, trackedEntity) &&
                    Add(session, onlineEntity) &&
                    Add(session, commentData);
        }

        // Update
        else
        {
            // Tracked Entity
            var trackedEntity = session.find(TrackedEntity.class, commentData.GetId());
            var onlineEntity = session.find(OnlineEntity.class, commentData.GetId());

            if (trackedEntity == null)
            {
                ApplicationLog.Database()
                              .Error("TrackedEntity missing for comment:  " + commentData.GetId())
                              .Publish();
                throw new RuntimeException("TrackedEntity missing for comment: " + commentData.GetId());
            }
            if (onlineEntity == null)
            {
                ApplicationLog.Database()
                              .Error("OnlineEntity missing for comment:  " + commentData.GetId())
                              .Publish();
                throw new RuntimeException("OnlineEntity missing for comment: " + commentData.GetId());
            }

            // Tracked Entity:  Compare hash values
            var oldHashValue = trackedEntity.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData);

            // -> Create Comment History
            if (!oldHashValue.equals(newHashValue))
            {
                //ApplicationHelpers.Log(LogMessage.Info("Updating YoutubeComment entity (moving current to historical comment):  %1s", comment.GetId()));

                // Create Historical Comment (valid defaults are set for TrackedEntity)
                var historicalCommentTrackedEntity = new TrackedEntity();
                var historicalComment = new YoutubeCommentHistorical();

                // -> ID is consistent for the hierarchy
                historicalComment.trackedEntityId = historicalCommentTrackedEntity.id;

                // -> Map Tracking Information (for this historical comment)
                historicalCommentTrackedEntity.apiCreated = trackedEntity.apiCreated;
                historicalCommentTrackedEntity.dateDeleted = null;

                // -> Map properties from current comment
                historicalComment.text = comment.text;

                // Hash Value:  Create tracking information for the historical comment
                historicalCommentTrackedEntity.hashValue = YoutubeEntityHashCalculator.CreateHashValue(
                        historicalComment);   // Calculate hash value

                // Validate
                if (!entityValidator.Validate(historicalComment) ||
                        !entityValidator.Validate(historicalCommentTrackedEntity))
                {
                    ApplicationLog.Database()
                                  .Error(entityValidator.GetLastValidationMessage());
                    return false;
                }

                // Persist Comment History
                var result = Add(session, historicalCommentTrackedEntity) &&
                        Add(session, historicalComment);

                if (!result)
                    return false;

                // Map Values: Scalars for the YoutubeComment
                comment = YoutubeEntityMapper.Map(commentData);

                // Tracked Entity: Update the modification date
                trackedEntity.dateModified = Instant.now();

                // Online Entity:  Set "unread" to notify user of change
                onlineEntity.unread = true;

                // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                return Update(session, trackedEntity) &&
                        Update(session, onlineEntity) &&
                        Update(session, comment);
            }
            else
                return true;
        }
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

            // ORM Classes
            configuration.addAnnotatedClass(ChannelView.class);
            configuration.addAnnotatedClass(CommentHistoricalView.class);
            configuration.addAnnotatedClass(CommentView.class);
            configuration.addAnnotatedClass(Language.class);
            configuration.addAnnotatedClass(LiveChatView.class);
            configuration.addAnnotatedClass(LocalComment.class);
            configuration.addAnnotatedClass(LocalCommentView.class);
            configuration.addAnnotatedClass(OnlineEntity.class);
            configuration.addAnnotatedClass(SearchFilter.class);
            configuration.addAnnotatedClass(ServiceRunner.class);
            configuration.addAnnotatedClass(ServiceRunnerLog.class);
            configuration.addAnnotatedClass(ServiceRunnerType.class);
            configuration.addAnnotatedClass(TrackedEntity.class);
            configuration.addAnnotatedClass(UserGroup.class);
            configuration.addAnnotatedClass(UserGroupUserMap.class);
            configuration.addAnnotatedClass(UserGroupView.class);
            configuration.addAnnotatedClass(UserView.class);
            configuration.addAnnotatedClass(VideoView.class);
            configuration.addAnnotatedClass(YoutubeChannel.class);
            configuration.addAnnotatedClass(YoutubeChat.class);
            configuration.addAnnotatedClass(YoutubeComment.class);
            configuration.addAnnotatedClass(YoutubeCommentHistorical.class);
            configuration.addAnnotatedClass(YoutubeUser.class);
            configuration.addAnnotatedClass(YoutubeUserChannelMap.class);
            configuration.addAnnotatedClass(YoutubeVideo.class);
            configuration.addAnnotatedClass(YoutubeVideoExtension.class);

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
