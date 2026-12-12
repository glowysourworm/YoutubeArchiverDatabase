package YoutubeArchiverDatabase.Model;

/// Model that describes the SearchFilter actual search parameters. These are serialized
/// and stored as JSON in the database table SearchFilter.
public class SearchFilterModel
{
    public Class<?> entityType;
    public SearchFilterTree searchTree;

    public SearchFilterModel()
    {
        this.searchTree = new  SearchFilterTree();
    }
}
