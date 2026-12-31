package YoutubeArchiverDatabase.service.databaseSession;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.model.service.YoutubeArchiverQueryBuilder;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.YoutubeEntityValidator;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.service.model.SessionResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import java.util.List;

// NOTE:  AutoCloseable DOES NOT END TRANSACTIONS!
public abstract class YoutubeArchiverSessionBase implements AutoCloseable
{
    private final Session session;

    public YoutubeArchiverSessionBase(Session session)
    {
        this.session = session;
    }

    /// Begins session transaction. DOES NOT HANDLE CURRENT TRANSACTION!
    public void BeginTransaction()
    {
        // Let this throw an exception if there are conflicts
        this.session.beginTransaction();
    }

    /// Ends the transaction and commits results. The application standard is to
    /// clear the session of data after committing. But, the session is left open.
    /// Also, autoclose DOES NOT END TRANSACTIONS!
    public void EndTransaction()
    {
        if (this.session.isDirty())
        {
            this.session.getTransaction().commit();
            //this.session.clear();
        }
    }

    protected <T extends YoutubeArchiverEntityBase> T Search(Session session, Class<T> type, SearchFilterModel search) throws HibernateException
    {
        var query = YoutubeArchiverQueryBuilder.SelectFromWhere(session, type, search);

        // JPA Criteria Query:  The "stream" methods are deprecated; and there's bugs related to using
        //                      the typical Java API - default results were being returned..!
        //
        var result = session.createQuery(query).getResultList();

        // This route seems to be safe
        if (!result.isEmpty())
            return result.getFirst();
        else
            return null;
    }

    protected boolean Add(Session session, YoutubeArchiverEntityBase...entities) throws HibernateException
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

    protected boolean Update(Session session, YoutubeArchiverEntityBase...entities) throws HibernateException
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

    public abstract <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateBulk(List<T> entities);
    public abstract <T extends YoutubeArchiverEntityBase> SessionResult AddUpdate(T entity);
    public abstract <T extends YoutubeArchiverEntityBase> SessionResult SelectMany(SearchFilterModel search);
    public abstract <T extends YoutubeArchiverEntityBase> SessionResult SelectOne(SearchFilterModel search);
    public abstract <T extends YoutubeArchiverEntityBase> SessionResult ApplyStoredProcedure(String name);
    public abstract SessionResult Count(SearchFilterModel search);
    public abstract <T extends YoutubeArchiverEntityBase> SessionResult Find(Object primaryKey);
}
