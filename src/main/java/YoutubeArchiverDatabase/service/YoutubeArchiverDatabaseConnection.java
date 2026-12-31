package YoutubeArchiverDatabase.service;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.service.databaseSession.AnyEntitySession;
import YoutubeArchiverDatabase.service.databaseSession.YoutubeArchiverSessionFactory;
import YoutubeArchiverDatabase.service.entity.*;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.service.model.SessionResult;
import YoutubeArchiverDatabase.service.model.SessionResultType;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

public class YoutubeArchiverDatabaseConnection implements IYoutubeArchiverDatabaseConnection, AutoCloseable
{
    private Session session;

    public YoutubeArchiverDatabaseConnection()
    {
        try
        {
            this.session = YoutubeArchiverSessionFactory.CreateNewSession();
        }
        catch (HibernateException ex)
        {
            ApplicationLog.Database()
                          .Error("Error opening database session: " + ex.getMessage(), ex)
                          .Publish();

            this.session = null;
        }
    }

    public EntityResult AddUpdateChannels(List<ChannelView> entities) throws Exception
    {
        return ExecuteChannelService(service ->
        {
            return service.AddUpdateBulkChannelsFromViews(entities);
        });
    }
    public EntityResult ApplyYoutubeMetadata(YoutubeVideoMetadata metadata) throws Exception
    {
        return ExecuteMetadataService(service ->
        {
            return service.ApplyMetadata(metadata);
        });
    }
    public EntityResult ApplyLiveChat(YoutubeLiveChat liveChat) throws Exception
    {
        return ExecuteLiveChatService(service ->
        {
            return service.ApplyYoutubeLiveChat(liveChat);
        });
    }
    public EntityResult ApplyMediaDownload(String videoId, Path mediaFile, boolean audioOnly) throws Exception
    {
        return ExecuteVideoService(service ->
        {
            return service.ApplyMediaDownloadResult(videoId, mediaFile, audioOnly);
        });
    }
    public <T extends YoutubeArchiverEntityBase> EntityResult AddUpdate(Class<T> entityType, T entity) throws Exception
    {
        return ExecuteAnyService(service ->
        {
            return EntityResult.From(service.AddUpdate(entityType, entity));
        });
    }
    public <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateBulk(Class<T> entityType, List<T> entities) throws Exception
    {
        return ExecuteAnyService(service ->
        {
            return service.AddUpdateBulk(entityType, entities);
        });
    }
    public <T extends YoutubeArchiverEntityBase> EntityResult ApplyStoredProcedure(Class<T> entityType, String name) throws Exception
    {
        return ExecuteAnySession(entityType, session ->
        {
            return EntityResult.From(session.ApplyStoredProcedure(name));
        });
    }
    public EntityResult SelectMany(SearchFilterModel search) throws Exception
    {
        return ExecuteAnySession(search.getEntityType(), session ->
        {
            return EntityResult.From(session.SelectMany(search));
        });
    }
    public EntityResult SelectOne(SearchFilterModel search) throws Exception
    {
        return ExecuteAnySession(search.getEntityType(), session ->
        {
            return EntityResult.From(session.SelectOne(search));
        });
    }
    public EntityResult Count(SearchFilterModel search) throws Exception
    {
        return ExecuteAnySession(search.getEntityType(), session ->
        {
            return EntityResult.From(session.Count(search));
        });
    }
    public <T extends YoutubeArchiverEntityBase> EntityResult Find(Class<T> entityType, Object primaryKey) throws Exception
    {
        return ExecuteAnyService(service ->
        {
            var result = service.Find(entityType, primaryKey);

            var sessionResult = SessionResult.FromSingle(entityType,result != null, result, SessionResultType.Select);

            return EntityResult.From(sessionResult);
        });
    }
    private EntityResult ExecuteChannelService(Function<YoutubeChannelEntityService, EntityResult> entityMethod) throws Exception
    {
        VerifySession();

        try (var service = new YoutubeChannelEntityService(this.session))
        {
            BeginTransaction();
            var entityResult = entityMethod.apply(service);
            EndTransaction(entityResult);

            return entityResult;
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Error("Error running database service: " + ex.getMessage(), ex)
                          .Publish();
            throw ex;
        }
    }
    private EntityResult ExecuteVideoService(Function<YoutubeVideoEntityService, EntityResult> entityMethod) throws Exception
    {
        VerifySession();

        try (var service = new YoutubeVideoEntityService(this.session))
        {
            BeginTransaction();
            var entityResult = entityMethod.apply(service);
            EndTransaction(entityResult);

            return entityResult;
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Error("Error running database service: " + ex.getMessage(), ex)
                          .Publish();
            throw ex;
        }
    }
    private EntityResult ExecuteLiveChatService(Function<YoutubeLiveChatEntityService, EntityResult> entityMethod) throws Exception
    {
        VerifySession();

        try (var service = new YoutubeLiveChatEntityService(this.session))
        {
            BeginTransaction();
            var entityResult = entityMethod.apply(service);
            EndTransaction(entityResult);

            return entityResult;
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Error("Error running database service: " + ex.getMessage(), ex)
                          .Publish();
            throw ex;
        }
    }
    private EntityResult ExecuteMetadataService(Function<YoutubeMetadataEntityService, EntityResult> entityMethod) throws Exception
    {
        VerifySession();

        try (var service = new YoutubeMetadataEntityService(this.session))
        {
            BeginTransaction();
            var entityResult = entityMethod.apply(service);
            EndTransaction(entityResult);

            return entityResult;
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Error("Error running database service: " + ex.getMessage(), ex)
                          .Publish();
            throw ex;
        }
    }
    private EntityResult ExecuteAnyService(Function<AnyEntityService, EntityResult> entityMethod) throws Exception
    {
        VerifySession();

        try (var service = new AnyEntityService(this.session))
        {
            BeginTransaction();
            var entityResult = entityMethod.apply(service);
            EndTransaction(entityResult);

            return entityResult;
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Error("Error running database service: " + ex.getMessage(), ex)
                          .Publish();
            throw ex;
        }
    }
    private <T extends YoutubeArchiverEntityBase> EntityResult ExecuteAnySession(Class<T> entityType, Function<AnyEntitySession, EntityResult> entityMethod) throws Exception
    {
        VerifySession();

        try (var service = new AnyEntitySession(entityType, this.session))
        {
            BeginTransaction();
            var entityResult = entityMethod.apply(service);
            EndTransaction(entityResult);

            return entityResult;
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Error("Error running database service: " + ex.getMessage(), ex)
                          .Publish();
            throw ex;
        }
    }
    private void VerifySession() throws HibernateException
    {
        // No Session
        if (this.session == null)
        {
            ApplicationLog.Database().Trace("Session connection lost, re-opening session");

            this.session = YoutubeArchiverSessionFactory.CreateNewSession();

            if (this.session != null)
                ApplicationLog.Database().Trace("Session connection re-established");
            else
                throw new HibernateException("Session connection lost! Please check database service and configuration to fix the connection.");
        }

        // Un-opened Session (probably happens on a stale connection)
        else if (!this.session.isOpen())
            throw new HibernateException("Stale session was accessed by database code! This means that the session was either un-tended while not properly closed.");
    }
    private void BeginTransaction()
    {
        this.session.beginTransaction();
    }
    private void EndTransaction(EntityResult result)
    {
        var anyChanges = this.session.isDirty();

        // Active Transaction
        if (anyChanges && this.session.getTransaction().isActive())
        {
            this.session.getTransaction().commit();
        }

        this.session.clear();
        this.session.close();
        this.session = null;

        // Info Log (Trace logs individual entities)
        //ApplicationLog.Database().Info(result.GetFormattedResult()).Publish();

        // Event Aggregator:  Update any listeners
        if (anyChanges)
        {
            if (EventAggregator.HasEvent(DatabaseChangedEvent.class))
                EventAggregator.GetEvent(DatabaseChangedEvent.class)
                               .Publish(result);
        }

        // Transaction Log:  Publish set of messages for the transaction
        result.PublishSessionLogs();
    }

    @Override
    public void close() throws HibernateException
    {
        if (this.session != null)
        {
            if (this.session.isOpen())
            {
                if (this.session.isDirty())
                    throw new HibernateException("Trying to close session that is still dirty! Either commit changes and synchronize, or clear the session before closing");

                this.session.close();
            }

            this.session = null;
        }
    }
}
