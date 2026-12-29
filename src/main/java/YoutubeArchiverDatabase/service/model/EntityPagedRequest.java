package YoutubeArchiverDatabase.service.model;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;

public class EntityPagedRequest<T extends YoutubeArchiverEntityBase>
{
    public final SearchFilterModel searchModel;
    public final Class<T> entityType;
    public final int pageNumber;
    public final int pageSize;

    public EntityPagedRequest(Class<T> entityType, SearchFilterModel searchModel, int pageNumber, int pageSize)
    {
        this.entityType = entityType;
        this.searchModel = searchModel;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }
}
