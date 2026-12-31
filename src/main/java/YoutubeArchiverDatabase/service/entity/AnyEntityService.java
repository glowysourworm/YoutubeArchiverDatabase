package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.databaseSession.AnyEntitySession;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.service.model.SessionResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.util.List;

public class AnyEntityService implements AutoCloseable
{
    // Open session to the database
    private final Session session;

    public AnyEntityService(Session session)
    {
        this.session = session;
    }

    public <T extends YoutubeArchiverEntityBase> T Find(Class<T> entityType, Object primaryKey)
    {
        try (var entitySession = new AnyEntitySession(entityType, this.session))
        {
            var result = entitySession.Find(primaryKey);
            return result.GetSinglePayload(entityType);
        }
        catch (Exception ex)
        {
            ApplicationLog.Database().Trace("Error querying for entity: " + ex.getMessage(), ex).Publish();
            return null;
        }
    }

    public <T extends YoutubeArchiverEntityBase> T Search(Class<T> entityType, SearchFilterModel search)
    {
        try (var entitySession = new AnyEntitySession(entityType, this.session))
        {
            var result = entitySession.SelectMany(search);

            return result.GetSinglePayload(entityType);
        }
        catch (Exception ex)
        {
            ApplicationLog.Database().Trace("Error querying for entity: " + ex.getMessage(), ex).Publish();
            return null;
        }
    }

    public <T extends YoutubeArchiverEntityBase> SessionResult AddUpdate(Class<T> entityType, T entity)
    {
        try (var entitySession = new AnyEntitySession(entityType, this.session))
        {
            return entitySession.AddUpdate(entity);
        }
        catch (Exception ex)
        {
            ApplicationLog.Database().Trace("Error persisting entity: " + ex.getMessage(), ex).Publish();
            return SessionResult.Error("Error persisting entity: " + ex.getMessage());
        }
    }

    public <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateBulk(Class<T> entityType, List<T> entities)
    {
        try (var entitySession = new AnyEntitySession(entityType, this.session))
        {
            return entitySession.AddUpdateBulk(entities);
        }
        catch (Exception ex)
        {
            ApplicationLog.Database().Trace("Error persisting entities: " + ex.getMessage(), ex).Publish();
            return EntityResult.Error("Error persisting entities: " + ex.getMessage());
        }
    }

    protected <T extends YoutubeArchiverEntityBase> EntityResult Persist(T...entities)
    {
        var result = EntityResult.Default();

        for (var entity : entities)
        {
            // UNCHECKED TYPE! (Each entity may be of a different type!)
            try(var entitySession = new AnyEntitySession(entity.getClass(), this.session))
            {
                // Begin Transaction
                entitySession.BeginTransaction();

                // Any Entity => Our entity collection should be handled
                // appropriately by separate transactions. But, there's a
                // lot of code between here and there... it is type checked
                // so the pattern will do well if we're careful.
                result.Merge(entitySession.AddUpdate((T)entity));

                // COMMIT!  The session management is supposed to be left to the YoutubeArchiverDatabaseConnection.
                //          However, the pattern has trouble when there's individual transactions to commit. So,
                //          there will be transactions committed here, also.
                //
                //          If there are design conflicts, then it might be better to establish a base for transaction
                //          managing components. The session itself may have many transactions; but we need to know when
                //          events or exceptions happen - ideally in one spot.
                //
                //          We'll add Begin / End (transaction) methods to the base YoutubeArchiverSessionBase to start...
                entitySession.EndTransaction();
            }
            catch ( Exception ex)
            {
                // Trace Log
                ApplicationLog.Database().Trace("Error persisting entity: " + ex.getMessage(), ex).Publish();

                // UI Log
                result.SetError("Error persisting entity: " + entity.GetName());
            }
        }

        return result;
    }

    @Override
    public void close() throws Exception
    {
        // DO NOT CLOSE SESSION:  Please see the rest of the database / entity pattern
        //                        to see session handling.
    }
}
