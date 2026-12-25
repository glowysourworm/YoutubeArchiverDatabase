package YoutubeArchiverDatabase.Service.ServiceModel;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverEntityBase;

import java.util.List;

public class EntityPagedResult<T extends YoutubeArchiverEntityBase>
{
    public final List<T> entities;
    public final long totalEntityCount;
    public final long totalSearchEntityCount;
    public final int totalSearchPageCount;
    public final int pageIndex;
    public final int pageSize;

    public EntityPagedResult(List<T> entities, long totalEntityCount, long totalSearchEntityCount, int totalSearchPageCount, int pageIndex, int pageSize)
    {
        this.entities = entities;
        this.totalEntityCount = totalEntityCount;
        this.totalSearchEntityCount = totalSearchEntityCount;
        this.totalSearchPageCount = totalSearchPageCount;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }
}
