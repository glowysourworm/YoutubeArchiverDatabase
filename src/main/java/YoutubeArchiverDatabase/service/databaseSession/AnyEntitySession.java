package YoutubeArchiverDatabase.service.databaseSession;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.model.service.YoutubeArchiverQueryBuilder;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.service.model.SessionResult;
import YoutubeArchiverDatabase.service.model.SessionResultType;
import YoutubeArchiverDatabase.utility.ApplicationHelpers;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class AnyEntitySession extends YoutubeArchiverSessionBase implements AutoCloseable
{
    private final Class<? extends YoutubeArchiverEntityBase> entityType;
    private final Session session;

    public AnyEntitySession(Class<? extends YoutubeArchiverEntityBase> entityType, Session session)
    {
        super(session);

        this.session = session;
        this.entityType = entityType;
    }

    /// Handles bulk insert / updates session interactions. NOTE:  The transaction is usually
    /// handled by the base class. So, this code will be clearing and committing transactions;
    /// and the base class code will be considered. (Batch size = 50)
    /// @param entities Entities to commit using bulk transactions (batches)
    /// @return Result for the bulk transaction(s)
    @Override
    public <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateBulk(List<T> entities)
    {
        var result = EntityResult.Default();
        var batchSize = 50;
        Transaction transaction = null;

        // Apply Entities to Session
        for (var entity : entities)
        {
            // Next Transaction
            if (!session.getTransaction().isActive())
                 transaction = session.beginTransaction();

            // Must complete this transaction for the entity hierarchy to be
            // all together. This session result stores the entity in the session
            // context; but it is not yet committed.
            var nextResult = AddUpdate(entity);

            // Append Result
            result.Merge(nextResult);

            // Session (no changes) (error, typically validation)
            if (!nextResult.GetSessionResult())
            {
                session.clear();
                return result;
            }

            // Session (success) (check batch size)
            else if (result.GetPayload(this.entityType).size() % batchSize == 0)
            {
                session.getTransaction().commit();
                session.clear();
            }
        }

        // Check Trailing Batch
        if (transaction != null && transaction.isActive())
        {
            transaction.commit();
            session.clear();
        }

        // -> Commit
        return result;
    }

    @Override
    public <T extends YoutubeArchiverEntityBase> SessionResult AddUpdate(T data)
    {
        var existing = data.GetId() != null ? session.find(data.getClass(), data.GetId()) : null;

        // Add
        if (existing == null)
        {
            existing = ApplicationHelpers.CreateMapper(false).convertValue(data, data.getClass());

            // Validate -> Add
            return SessionResult.FromSingle((Class<T>)this.entityType, Add(session, existing), (T)existing, SessionResultType.Add);
        }

        // Update
        else
        {
            existing = ApplicationHelpers.CreateMapper(false).convertValue(data, data.getClass());

            // Validate -> Update
            return SessionResult.FromSingle((Class<T>)this.entityType, Update(session, existing), (T)existing, SessionResultType.Update);
        }
    }

    @Override
    public <T extends YoutubeArchiverEntityBase> SessionResult SelectMany(SearchFilterModel search)
    {
        // No Paging
        if (!search.isUsePaging())
        {
            var collectionCQ = YoutubeArchiverQueryBuilder.SelectFromWhere(session, this.entityType, search);
            var collection = session.createQuery(collectionCQ).getResultList();

            return SessionResult.FromMany((Class<T>)this.entityType, collection != null, (List<T>)collection, SessionResultType.Select);
        }

        // Paging
        else
        {
            // Build Queries
            var collectionCQ = YoutubeArchiverQueryBuilder.SelectFromWhere(session, this.entityType, search);
            var countCQ = YoutubeArchiverQueryBuilder.SelectCountFromWhere(session, this.entityType, SearchFilterModel.Default(this.entityType));
            var searchCountCQ = YoutubeArchiverQueryBuilder.SelectCountFromWhere(session, this.entityType, search);

            // Limit + Offset (paging)
            var collectionQuery = session.createQuery(collectionCQ)
                                         .setFirstResult((search.getPageNumber() - 1) * search.getPageSize())
                                         .setMaxResults(search.getPageSize());

            var count = session.createQuery(countCQ).getSingleResult();
            var searchCount = session.createQuery(searchCountCQ).getSingleResult();


            // Table Page Result
            var collection = collectionQuery.getResultList();

            return SessionResult.FromManyPaged((Class<T>)this.entityType,
                                               collection != null,
                                               (List<T>)collection,
                                               SessionResultType.Select,
                                               searchCount == null ? 0L : searchCount,
                                               count == null ? 0L : count);
        }
    }

    @Override
    public <T extends YoutubeArchiverEntityBase> SessionResult SelectOne(SearchFilterModel search)
    {
        // JPA Criteria Query
        var criteriaQuery = YoutubeArchiverQueryBuilder.SelectFromWhere(session, this.entityType, search);

        // Get First Result
        var list = session.createQuery(criteriaQuery).getResultList();
        var entity = list.isEmpty() ? null : list.get(0);

        return SessionResult.FromSingle((Class<T>)this.entityType, entity != null, (T)entity, SessionResultType.Select);
    }

    @Override
    public <T extends YoutubeArchiverEntityBase> SessionResult ApplyStoredProcedure(String name)
    {
        return null;
    }

    @Override
    public SessionResult Count(SearchFilterModel search)
    {
        var countQuery = YoutubeArchiverQueryBuilder.SelectCountFromWhere(session, this.entityType, search);
        var count = session.createQuery(countQuery)
                           .getSingleResult();

        return SessionResult.FromSingle(Long.class, true, count, SessionResultType.Select);
    }

    @Override
    public <T extends YoutubeArchiverEntityBase> SessionResult Find(Object primaryKey)
    {
        var result = session.find(this.entityType, primaryKey);

        return SessionResult.FromSingle((Class<T>)this.entityType, result != null, (T)result, SessionResultType.Select);
    }

    @Override
    public void close() throws Exception
    {
        // Nothing to do:  This was originally intended for the SessionBase hierarchy to
        // be the actual try / catch.. but layering the database services changed the design
    }
}
