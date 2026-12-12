package YoutubeArchiverDatabase.Model;

public class SearchFilterTree
{
    public SearchFilterTerm root;

    public SearchFilterTree()
    {
        this.root = new SearchFilterTerm();
    }
}
