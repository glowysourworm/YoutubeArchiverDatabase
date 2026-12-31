package YoutubeArchiverDatabase.service.model;

public class EntityPageData
{
    public long totalEntityCount;
    public long totalSearchEntityCount;
    public int totalSearchPageCount;
    public int pageIndex;
    public int pageSize;

    public EntityPageData()
    {
        this.totalEntityCount = 0;
        this.totalSearchEntityCount = 0;
        this.totalSearchPageCount = 0;
        this.pageIndex = 0;
        this.pageSize = 0;
    }
}
