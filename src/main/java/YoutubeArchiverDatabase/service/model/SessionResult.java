package YoutubeArchiverDatabase.service.model;

import YoutubeArchiverDatabase.exception.UnhandledTypeException;

import java.util.ArrayList;
import java.util.List;

public class SessionResult
{
    private List<Object> entities;
    private List<Object> entitiesFailed;
    private String errorMessage;
    private Class<?> entityType;

    /// Set to true if the session was successful
    private boolean sessionResult;
    private boolean sessionChanges;
    private boolean sessionError;

    private int addCount;
    private int updateCount;
    private int deleteCount;

    // Part of the page data:  The total count will be the entities array length
    private long totalEntityCount;
    private long searchEntityCount;
    private boolean isPaged;

    private SessionResult()
    {
        Reset();
    }

    public <T> T GetSinglePayload(Class<T> resultType)
    {
        if (this.entityType != resultType)
            throw new IllegalArgumentException("Unexpected result type:  this must match the entity type for the session");

        if (this.entities.isEmpty())
            return null;

        if (this.entities.size() > 1)
            throw new IllegalStateException("Session result is not a single item");

        return (T)this.entities.getFirst();
    }
    public <T> List<T> GetPayload(Class<T> resultType)
    {
        if (this.entityType != resultType)
            throw new IllegalArgumentException("Unexpected result type:  this must match the entity type for the session");

        return this.entities
                   .stream()
                   .map(item -> (T)item)
                   .toList();
    }
    public boolean GetSessionResult()
    {
        return this.sessionResult;
    }
    public boolean GetSessionHasChanges()
    {
        return this.sessionChanges;
    }
    public boolean GetSessionError()
    {
        return this.sessionError;
    }
    public boolean GetIsPaged()
    {
        return this.isPaged;
    }
    public String GetErrorMessage()
    {
        return this.errorMessage;
    }
    public Class<?> GetEntityType()
    {
        return  this.entityType;
    }
    public int GetCount(SessionResultType resultType)
    {
        switch (resultType)
        {
            case Select: return this.entities.size();
            case Add:    return this.addCount;
            case Update: return this.updateCount;
            case Delete: return this.deleteCount;
            case Error:  return this.entitiesFailed.size();
            default:
                throw new UnhandledTypeException("Unhandled session result type: " + resultType);
        }
    }
    public EntityPageData CalculatePageInfo(int pageNumber, int pageSize)
    {
        if (!this.isPaged)
            throw new IllegalArgumentException("Session result was not from a paged query");

        var result = new EntityPageData();

        result.pageIndex =  pageNumber - 1;
        result.pageSize = pageSize;
        result.totalEntityCount = this.totalEntityCount;
        result.totalSearchEntityCount = this.searchEntityCount;
        result.totalSearchPageCount = Math.ceilDiv((int)this.searchEntityCount, pageSize);

        result.pageIndex = Math.clamp(result.pageIndex, 0,Integer.MAX_VALUE);
        result.pageSize = Math.clamp(result.pageSize, 0,Integer.MAX_VALUE);
        result.totalEntityCount = Math.clamp(result.totalEntityCount, 0,Integer.MAX_VALUE);
        result.totalSearchEntityCount = Math.clamp(result.totalSearchEntityCount, 0,Integer.MAX_VALUE);
        result.totalSearchPageCount = Math.clamp(result.totalSearchPageCount, 1,Integer.MAX_VALUE);    // Clamped to 1

        return result;
    }
    public void Reset()
    {
        this.sessionResult = true;                  // AND next result(s)
        this.sessionChanges = false;                // OR next result(s)
        this.entities = new  ArrayList<>();
        this.entitiesFailed = new  ArrayList<>();
        this.addCount = 0;
        this.updateCount = 0;
        this.deleteCount = 0;
        this.errorMessage = "";
        this.sessionError = false;
        this.totalEntityCount = 0;
        this.searchEntityCount = 0;
        this.isPaged = false;
        this.entityType = null;
    }

    public static SessionResult Default()
    {
        return new SessionResult();
    }
    public static SessionResult Error(String message)
    {
        var result = new SessionResult();

        result.sessionResult = false;
        result.sessionChanges = false;
        result.errorMessage = message;
        result.sessionError = true;

        return result;
    }
    public static <T> SessionResult FromSingle(Class<T> entityType, boolean success, T payload, SessionResultType type)
    {
        if (payload != null)
            return FromMany(entityType, success, List.of(payload), type);

        else
            return FromMany(entityType, success, List.of(), type);
    }
    public static <T> SessionResult FromManyPaged(Class<T> entityType, boolean success, List<T> payload, SessionResultType type, long searchEntityCount, long totalEntityCount)
    {
        var result = FromMany(entityType, success, payload, type);

        result.entityType = entityType;
        result.totalEntityCount = totalEntityCount;
        result.searchEntityCount = searchEntityCount;
        result.isPaged = true;

        return result;
    }
    public static <T> SessionResult FromMany(Class<T> entityType, boolean success, List<T> payload, SessionResultType type)
    {
        var result = new SessionResult();

        result.entityType = entityType;
        result.sessionResult &= success;
        result.sessionChanges |= success;

        if (success)
            result.entities.addAll(payload);
        else
            result.entitiesFailed.addAll(payload);

        switch (type)
        {
            case Select:
                break;
            case Add:
            {
                result.addCount += payload.size();
            }
            break;
            case Update:
            {
                result.updateCount += payload.size();
            }
            break;
            case Delete:
            {
                result.deleteCount += payload.size();
            }
            break;
            default:
                throw new UnhandledTypeException("Unhandled session result type: " + type);
        }

        return result;
    }
}
