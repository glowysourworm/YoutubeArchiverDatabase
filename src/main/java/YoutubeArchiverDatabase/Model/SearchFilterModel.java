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

    private SearchFilterModel()
    {
        this.searchTerms = new ArrayList<SearchFilterTerm>();
    }

    public static SearchFilterModel Default()
    {
        return new SearchFilterModel();
    }

    public static SearchFilterModel FromEquals(String fieldName, Object fieldFilter)
    {
        var result = new  SearchFilterModel();

        result.searchTerms.add(SearchFilterTerm.FromComparison(fieldName, fieldFilter, SearchFilterComparison.Equals));

        return result;
    }
}
