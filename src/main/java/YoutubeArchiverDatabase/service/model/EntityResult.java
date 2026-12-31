package YoutubeArchiverDatabase.service.model;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.utility.ApplicationLog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

public class EntityResult
{
    private HashMap<Class<?>, List<SessionResult>> sessionResults;
    private String errorMessage;
    private boolean hasError;

    private final String NormalLogFormat = "Database Changes: Added=(%1d), Updated=(%2d), Deleted=(%3d)";
    private final String ErrorLogFormat = "Database Entity Issue(s): %1s";
    private final String ExceptionLogFormat = "Database Error: %1s";

    private EntityResult()
    {
        this.sessionResults = new HashMap<>();
        this.errorMessage = null;
        this.hasError = false;
    }
    public static EntityResult Default()
    {
        return new EntityResult();
    }
    public static EntityResult Error(String message)
    {
        var result = new  EntityResult();

        result.errorMessage = message;
        result.hasError = true;

        return result;
    }
    public static EntityResult From(SessionResult sessionResult)
    {
        var result =  new EntityResult();

        result.Merge(sessionResult);

        return result;
    }
    public <T> T GetSinglePayload(Class<T> resultType)
    {
        var results = GetPayload(resultType);

        if (results.isEmpty())
            return null;

        if (results.size() > 1)
            throw new IllegalStateException("Entity result is not a single item");

        return (T)results.getFirst();
    }
    public <T> List<T> GetPayload(Class<T> resultType)
    {
        if (!sessionResults.containsKey(resultType))
            throw new IllegalArgumentException("Unexpected Result type: " + resultType);

        return this.sessionResults
                   .get(resultType)
                   .stream()
                   .flatMap(item -> item.GetPayload(resultType).stream())
                   .toList();
    }
    public <T> boolean HasResults(Class<T> resultType)
    {
        return this.sessionResults.containsKey(resultType);
    }
    public <T> boolean HasSingleResult(Class<T> resultType)
    {
        if (!this.sessionResults.containsKey(resultType))
            return false;

        else
            return this.GetPayload(resultType).size() == 1;
    }
    public boolean HasDatabaseErrors()
    {
        return getFlatStream().mapToInt(item -> item.GetCount(SessionResultType.Error)).sum() > 0;
    }
    public boolean HasSessionErrors()
    {
        return getFlatStream().anyMatch(SessionResult::GetSessionError);
    }
    public boolean HasChanges()
    {
        return getFlatStream().anyMatch(SessionResult::GetSessionHasChanges);
    }
    public void Merge(SessionResult sessionResult)
    {
        if (this.hasError)
            throw new IllegalStateException("Cannot modify entity result in the error state");

        // PAGE DATA CONFLICT!
        if (sessionResult.GetIsPaged() &&
            HasPaging(sessionResult.GetEntityType()) &&
           !this.sessionResults.isEmpty() &&
           !this.sessionResults.containsKey(sessionResult.GetEntityType()))
        {
            throw new IllegalStateException("Entity Result paging conflict! Can only have one result type with paging!");
        }

        if (this.sessionResults.containsKey(sessionResult.GetEntityType()))
            this.sessionResults.get(sessionResult.GetEntityType()).add(sessionResult);

        else
            this.sessionResults.put(sessionResult.GetEntityType(), new ArrayList<>(List.of(sessionResult)));
    }
    public void Merge(EntityResult result)
    {
        // Procedure:  We can handle many session result types; but we can only handle
        //             paging for one request at a time..
        //
        // 1) Add session result to the typed HashMap
        //      -> Apply only one page result (otherwise throw exception)
        //      -> OR the error result in (we'll keep only one error message)
        //
        // 2) Page information is calculated in the session results.. We'll
        //    pass it through to the session result using CalculatePageInfo
        //
        for (var entityType : result.sessionResults.keySet())
        {
            for (var sessionResult : result.sessionResults.get(entityType))
            {
                // Checks paging conflict
                Merge(sessionResult);

                // Page data is calculated when the front end calls for
                // the session with page data
            }
        }

        if (result.hasError)
            this.hasError |= true;

        if (result.errorMessage != null && !result.errorMessage.isEmpty())
            this.errorMessage += result.errorMessage;
    }
    public void SetError(String errorMessage)
    {
        this.errorMessage = errorMessage;
        this.hasError = true;
    }
    public int GetSessionCount()
    {
        return (int)getFlatStream().count();
    }
    public boolean HasPaging(Class<?> entityType)
    {
        if (!HasResults(entityType))
            return false;

        return this.sessionResults
                   .get(entityType)
                   .stream()
                   .anyMatch(SessionResult::GetIsPaged);
    }

    public <T extends YoutubeArchiverEntityBase> EntityPageData CalculatePageInfo(Class<T> entityType, int pageNumber, int pageSize)
    {
        if (!HasResults(entityType))
            throw new IllegalArgumentException("Unexpected page info request. Result type not found.");

        if (this.sessionResults.get(entityType).size() > 1)
            throw new IllegalArgumentException("Invalid page request:  The entity type has more than one session result");

        return this.sessionResults
                   .get(entityType)
                   .getFirst()
                   .CalculatePageInfo(pageNumber, pageSize);
    }

    public void PublishSessionLogs()
    {
        // Procedure:  We want to limit the number of logging to just pertinent information.
        //             There are three types of messages:  Entity related errors (e.g. validation);
        //             Entity insert / update / delete tallies; and actual runtime errors related
        //             to any exceptions thrown. There should typically be just one of these!
        //
        //             We'll publish just one exception message, one tally, and limit the
        //             validation messages to a verbosity flag. Right now, they're considered
        //             Trace messages.
        //

        var addedCount = getFlatStream().mapToInt(item -> item.GetCount(SessionResultType.Add)).sum();
        var updatedCount = getFlatStream().mapToInt(item -> item.GetCount(SessionResultType.Update)).sum();
        var deletedCount = getFlatStream().mapToInt(item -> item.GetCount(SessionResultType.Delete)).sum();


        var exceptionSession = getFlatStream().filter(SessionResult::GetSessionError).findFirst().orElse(null);
        var errorSessions = getFlatStream().filter(item -> !item.GetSessionResult()).toList();

        // Success Log
        if ((addedCount + updatedCount + deletedCount) > 0)
        {
            // -> INFO
            ApplicationLog.Database()
                          .Info(String.format(this.NormalLogFormat,addedCount, updatedCount, deletedCount))
                          .Publish();
        }

        // Error Log
        if (!errorSessions.isEmpty())
        {
            for (var session : errorSessions)
            {
                // -> TRACE
                ApplicationLog.Database()
                              .Trace(String.format(this.ErrorLogFormat, session.GetErrorMessage()))
                              .Publish();
            }
        }

        // Error Log (exception)
        if (exceptionSession != null)
        {
            // -> ERROR
            ApplicationLog.Database()
                          .Trace(String.format(this.ExceptionLogFormat, exceptionSession.GetErrorMessage()))
                          .Publish();
        }
    }

    private List<SessionResult> getFlatList()
    {
        return this.sessionResults
                .values()
                .stream()
                .flatMap(Collection::stream)
                .toList();
    }
    private Stream<SessionResult> getFlatStream()
    {
        return this.sessionResults
                .values()
                .stream()
                .flatMap(Collection::stream);
    }
}
