package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.DatabaseChangedEventData;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class YoutubeArchiverDatabaseConnection implements AutoCloseable
{
    // Application Configuration
    private final Configuration configuration;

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

    public YoutubeArchiverDatabaseConnection(Configuration config)
    {
        this.configuration = config;
    }

    /// Returns collection of entities for the specified type
    /// @return Collection entities (loaded according to the persistence configuration)
    /// @param <T> Type of entity
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntities(Class<T> type)
    {
        var result = new AtomicReference<List<T>>();

        if (ExecuteDB(false,session ->
        {
            var collection = session.createNativeQuery(String.format("SELECT * FROM %1s", type.getSimpleName()), type)
                                    .getResultList();

            result.set(collection);
        }))
            return result.get();

        return new ArrayList<>();
    }

    /// Returns entity with primary key specified by a String
    /// @param type Type of entity
    /// @param id String ID of the entity (primary key)
    /// @return Loaded entity
    /// @param <T> Type of entity
    public <T extends YoutubeArchiverEntityBase> T GetEntity(Class<T> type, String id)
    {
        var result = new AtomicReference<T>();

        if (ExecuteDB(false, session -> result.set(session.find(type, id))))
            return result.get();

        return null;
    }

    public <T extends YoutubeArchiverEntityBase> int GetEntityCount(Class<T> type)
    {
        var result = new AtomicInteger(0);

        if (ExecuteDB(false,session ->
        {
            var count = session.createNativeQuery(String.format("SELECT COUNT(*) FROM %1s;", type.getSimpleName()))
                               .getSingleResult();

            result.set(((Number)count).intValue());
        }))
            return result.get();

        return 0;
    }

    /// Returns list of videos for the provided channel
    /// @param channelId Id of the channel (in the local database)
    /// @return List of videos currently retrieved for the channel
    public List<Video> GetVideosForChannel(String channelId)
    {
        if (channelId == null ||  channelId.isBlank())
            throw new IllegalArgumentException("Invalid channel id");

        var result = new AtomicReference<List<Video>>();

        if (ExecuteDB(false,session ->
        {
            var query = String.format("SELECT * FROM %1s WHERE channelId='%2s';",
                                       Video.class.getSimpleName(),
                                       channelId);

            var collection = session.createNativeQuery(query, Video.class)
                                    .getResultList();

            result.set(collection);
        }))
            return result.get();

        return new ArrayList<>();
    }

    /// Returns list of comments for the provided video
    /// @param videoId Id of the channel (in the local database)
    /// @return List of comments currently retrieved for the video
    public List<YoutubeComment> GetCommentsForVideo(String videoId)
    {
        if (videoId == null ||  videoId.isBlank())
            throw new IllegalArgumentException("Invalid video Id");

        var result = new AtomicReference<List<YoutubeComment>>();

        if (ExecuteDB(false,session ->
        {
            var query = String.format("SELECT * FROM %1s WHERE onlineEntityId='%2s';",
                                       YoutubeComment.class.getSimpleName(),
                                       videoId);

            var collection = session.createNativeQuery(query, YoutubeComment.class)
                                    .getResultList();

            result.set(collection);
        }))
            return result.get();

        return new ArrayList<>();
    }

    /// Returns the live chat (session messages) for this video. Returns an empty list by default.
    /// @param videoId Id of the video entity
    /// @return Set of live chat messages for the video
    public List<YoutubeChat> GetLiveChatForVideo(String videoId)
    {
        if (videoId == null ||  videoId.isBlank())
            throw new IllegalArgumentException("Invalid video Id");

        var result = new AtomicReference<List<YoutubeChat>>();

        if (ExecuteDB(false,session ->
        {
            var query = String.format("SELECT * FROM %1s WHERE videoId='%2s';",
                                      YoutubeChat.class.getSimpleName(),
                                      videoId);

            var collection = session.createNativeQuery(query, YoutubeChat.class)
                                    .getResultList();

            result.set(collection);
        }))
            return result.get();

        return new ArrayList<>();
    }

    /// Sets comment data to the database:  1) Existing comments will be checked for any
    /// changes to data. Historical comments will be created if there are changes + the
    /// caller's approval. 2) New comments will be persisted based on normal primary key
    /// checks.
    /// @param commentData Comment data to persist to the database
    /// @return True if the database execution was successful
    public boolean AddUpdateComment(YoutubeComment commentData)
    {
        var entityValidator = new YoutubeEntityValidator();

        // Validate
        if (!entityValidator.Validate(commentData))
        {
            ApplicationHelpers.Log(LogMessage.Error(entityValidator.GetLastValidationMessage()));
            return false;
        }

        return ExecuteDB(true, session ->
        {
            var comment = session.find(YoutubeComment.class, commentData.GetId());

            // Add
            if (comment == null)
            {
                ApplicationHelpers.Log(LogMessage.Info("Adding YoutubeComment entity to database:  %1s", commentData.GetId()));

                // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                session.persist(commentData.GetTrackedEntity());
                session.persist(commentData.GetOnlineEntity());
                session.persist(commentData);

                // Event Aggregator:  Update any listeners
                if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                    EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(true, false));
            }

            // Update
            else
            {
                var oldHashValue = comment.getHashValue();
                var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData);

                // -> Create Comment History
                if (!oldHashValue.equals(newHashValue))
                {
                    ApplicationHelpers.Log(LogMessage.Info("Updating YoutubeComment entity (moving current to historical comment):  %1s", comment.GetId()));

                    // Create Historical Comment (valid defaults are set for TrackedEntity + OnlineEntity)
                    var historicalComment = new YoutubeCommentHistorical();

                    // -> Map properties from current comment
                    historicalComment.setApiCreated(comment.getApiCreated());
                    historicalComment.setComment(comment);
                    historicalComment.setText(comment.getText());
                    historicalComment.setHashValue(YoutubeEntityHashCalculator.CreateHashValue(comment));   // Calculate hash value

                    // Validate
                    if (!entityValidator.Validate(historicalComment))
                    {
                        ApplicationHelpers.Log(LogMessage.Error(entityValidator.GetLastValidationMessage()));
                        return;
                    }

                    ApplicationHelpers.Log(LogMessage.Info("Persisting YoutubeCommentHistorical:  %1s", historicalComment.GetId()));

                    // Persist Comment History
                    session.persist(historicalComment);

                    // Map Values: Maps through the table hierarchy
                    comment = YoutubeEntityMapper.Map(commentData);

                    // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                    session.merge(comment.GetTrackedEntity());
                    session.merge(comment.GetOnlineEntity());
                    session.merge(comment);

                    ApplicationHelpers.Log(LogMessage.Info("Persisting YoutubeComment:  %1s", historicalComment.GetId()));

                    // Persist the entity (update)
                    session.merge(comment);

                    // Event Aggregator:  Update any listeners
                    if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                        EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(false, true));
                }
            }
        });
    }

    /// Sets entity data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    /// @param entity Entity to be persisted (must inherit the hashedValue field)
    /// @return True if the database execution was successful
    public boolean AddUpdateTrackedEntity(YoutubeArchiverEntityBase entity)
    {
        if (entity.GetTrackedEntity() == null)
            throw new IllegalArgumentException("Trying to Add/Update where GetTrackedEntity() is null");

        if (entity.GetOnlineEntity() != null)
            throw new IllegalArgumentException("Trying to Add/Update using improper method:   Please use AddUpdateOnlineEntity");

        if (YoutubeComment.class.isAssignableFrom(entity.getClass()))
            throw new IllegalArgumentException("Trying to Add/Update a comment using generic method. Please use AddUpdateComment() to track historical data");

        var entityValidator = new YoutubeEntityValidator();

        // Validate
        if (!entityValidator.Validate(entity))
        {
            ApplicationHelpers.Log(LogMessage.Error(entityValidator.GetLastValidationMessage()));
            return false;
        }

        return ExecuteDB(true, session ->
        {
            var existing = session.find(entity.getClass(), entity.GetId());

            // Add
            if (existing == null)
            {
                ApplicationHelpers.Log(LogMessage.Info("Adding %1s entity to database:  %2s", entity.getClass().getName(), entity.GetId()));

                // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                session.persist(entity.GetTrackedEntity());
                session.persist(entity);

                // Event Aggregator:  Update any listeners
                if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                    EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(true, false));
            }

            // Update
            else
            {
                var oldHashValue = existing.getHashValue();
                var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(entity);

                // -> User Changes
                if (!oldHashValue.equals(newHashValue))
                {
                    ApplicationHelpers.Log(LogMessage.Info("Updating %1s entity:  %2s", entity.getClass().getName(), existing.GetId()));

                    // Map Values: Maps through the table hierarchy
                    existing = YoutubeEntityMapper.Map(entity);

                    // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                    session.merge(existing.GetTrackedEntity());
                    session.merge(existing);

                    // Event Aggregator:  Update any listeners
                    if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                        EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(false, true));
                }
            }
        });
    }

    /// Sets entity data to the database:  1) Existing entity will be checked for any
    /// changes to data. 2) New entity will be persisted based on normal primary key
    /// checks.
    /// @param entity Entity to be persisted (must inherit the hashedValue field)
    /// @return True if the database execution was successful
    public boolean AddUpdateOnlineEntity(YoutubeArchiverEntityBase entity)
    {
        if (entity.GetOnlineEntity() == null)
            throw new IllegalArgumentException("Trying to Add/Update where GetOnlineEntity() is null. Please verify valid entity and proper method use.");

        if (YoutubeComment.class.isAssignableFrom(entity.getClass()))
            throw new IllegalArgumentException("Trying to Add/Update an comment using generic method. Please use AddUpdateComment() to track historical data");

        var entityValidator = new YoutubeEntityValidator();

        // Validate: (also validates table hierarchy)
        if (!entityValidator.Validate(entity))
        {
            ApplicationHelpers.Log(LogMessage.Error(entityValidator.GetLastValidationMessage()));
            return false;
        }

        return ExecuteDB(true, session ->
        {
            var existing = session.find(entity.getClass(), entity.GetId());

            // Add
            if (existing == null)
            {
                ApplicationHelpers.Log(LogMessage.Info("Adding %1s entity to database:  %2s", entity.getClass().getName(), entity.GetId()));

                // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                session.persist(entity.GetTrackedEntity());
                session.persist(entity.GetOnlineEntity());
                session.persist(entity);

                // Event Aggregator:  Update any listeners
                if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                    EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(true, false));
            }

            // Update
            else
            {
                var oldHashValue = existing.getHashValue();
                var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(entity);

                // Tracked Entity:  Update the hash value
                if (!oldHashValue.equals(newHashValue))
                {
                    ApplicationHelpers.Log(LogMessage.Info("Updating %1s entity:  %2s", entity.getClass().getName(), existing.GetId()));

                    // Map Values: Maps through the table hierarchy
                    existing = YoutubeEntityMapper.Map(entity);

                    // Table Hierarchy: Tracked Entity <- Online Entity <- Entity X
                    session.merge(existing.GetTrackedEntity());
                    session.merge(existing.GetOnlineEntity());
                    session.merge(existing);

                    // Event Aggregator:  Update any listeners
                    if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                        EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(false, true));
                }
            }
        });
    }

    public <T extends YoutubeArchiverEntityBase> boolean AddUpdate(T entity)
    {
        if (TrackedEntity.class.isAssignableFrom(entity.getClass()))
            throw new IllegalArgumentException("Trying to Add/Update an entity that has hash value tracking. Please use AddUpdateTrackedEntity()");

        var entityValidator = new YoutubeEntityValidator();

        // Validate
        if (!entityValidator.Validate(entity))
        {
            ApplicationHelpers.Log(LogMessage.Error(entityValidator.GetLastValidationMessage()));
            return false;
        }

        return ExecuteDB(true, session ->
        {
            var existing = session.find(entity.getClass(), entity.GetId());

            // Add
            if (existing == null)
            {
                ApplicationHelpers.Log(LogMessage.Info("Adding %1s entity to database:  %2s", entity.getClass().getName(), entity.GetId()));
                session.persist(entity);

                // Event Aggregator:  Update any listeners
                if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                    EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(true, false));
            }

            // Update
            else
            {
                ApplicationHelpers.Log(LogMessage.Info("Updating %1s entity:  %2s", entity.getClass().getName(), existing.GetId()));

                // Create Mapper
                var mapper = ApplicationHelpers.CreateMapper(false);

                // Map properties to new entity
                existing = mapper.convertValue(entity, entity.getClass());

                // Persist the entity (update)
                session.merge(existing);

                // Event Aggregator:  Update any listeners
                if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                    EventAggregator.GetEvent(DatabaseChangedEvent.class).Publish(new DatabaseChangedEventData(false, true));
            }
        });
    }

    public boolean ExecuteDB(boolean withTransaction, Consumer<Session> callback)
    {
        // Create SessionFactory and auto-close with try-with-resources.
        try
        {
            // Open / Retrieve Session Factory
            var factory = OpenDB();

            if (factory == null)
            {
                ApplicationHelpers.Log(LogMessage.Error("Database connection error! Please check application configuration"));
                return false;
            }

            var session = factory.openSession();

            if (!session.isOpen())
            {
                ApplicationHelpers.Log(LogMessage.Info("Database session open failed:  " + session.toString()));
                return false;
            }

            if (withTransaction)
            {
                //ApplicationHelpers.Log(LogMessage.Info("Database transaction started:  " + session.toString()));
                session.beginTransaction();
            }

            // Execute User Code
            callback.accept(session);

            if (withTransaction)
            {
                session.getTransaction().commit();
                //ApplicationHelpers.Log(LogMessage.Info("Database transaction completed:  " + session.toString()));
            }

            return true;
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error(e.getMessage(), e));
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

            properties.setProperty("hibernate.connection.driver_class", "org.mariadb.jdbc.Driver");
            //properties.setProperty("hibernate.connection.provider_class", "org.hibernate.c3p0.internal.C3P0ConnectionProvider");
            //properties.setProperty("hibernate.hbm2ddl.auto", "update");
            //properties.setProperty("show_sql", "true");
            properties.setProperty("hibernate.connection.pool_size", "10");

            configuration.addProperties(properties);

            // ORM Classes
            configuration.addAnnotatedClass(Channel.class);
            configuration.addAnnotatedClass(LocalComment.class);
            configuration.addAnnotatedClass(OnlineEntity.class);
            configuration.addAnnotatedClass(SearchFilter.class);
            configuration.addAnnotatedClass(ServiceRunner.class);
            configuration.addAnnotatedClass(TrackedEntity.class);
            configuration.addAnnotatedClass(UserGroup.class);
            configuration.addAnnotatedClass(UserGroupUserMap.class);
            configuration.addAnnotatedClass(Video.class);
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
            ApplicationHelpers.Log(LogMessage.Error("Error configuring database connection", e));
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
