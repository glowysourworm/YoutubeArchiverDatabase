package YoutubeArchiverDatabase.Model;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;

import java.util.ArrayList;
import java.util.List;

/// Model that describes the SearchFilter actual search parameters. These are serialized
/// and stored as JSON in the database table SearchFilter.
public class SearchFilterModel
{
    public Class<? extends YoutubeArchiverViewBase> entityType;
    public List<SearchFilterTerm> searchTerms;

    public SearchFilterModel()
    {
        this.searchTerms = new ArrayList<SearchFilterTerm>();
    }

    public static SearchFilterModel Default()
    {
        return new SearchFilterModel();
    }
}
