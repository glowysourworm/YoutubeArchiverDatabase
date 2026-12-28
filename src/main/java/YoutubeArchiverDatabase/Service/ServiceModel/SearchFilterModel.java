package YoutubeArchiverDatabase.Service.ServiceModel;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.ArrayList;
import java.util.List;

/// Model that describes the SearchFilter actual search parameters. These are serialized
/// and stored as JSON in the database table SearchFilter.
public class SearchFilterModel
{
    private Class<?> type;
    private List<SearchFilterTerm> searchTerms;

    @JsonCreator
    private SearchFilterModel()
    {
        this.searchTerms = new ArrayList<SearchFilterTerm>();
    }

    public Class<?> getType()
    {
        return this.type;
    }
    public void setType(Class<?> type)
    {
        this.type = type;
    }
    public List<SearchFilterTerm> getSearchTerms()
    {
        return this.searchTerms;
    }
    public void setSearchTerms(List<SearchFilterTerm> searchTerms)
    {
        this.searchTerms = searchTerms;
    }

    public static SearchFilterModel Default(Class<?> type)
    {
        var result = new SearchFilterModel();

        result.setType(type);

        return result;
    }
    public static SearchFilterModel FromEquals(Class<?> type, String fieldName, Object fieldFilter)
    {
        var result = new SearchFilterModel();

        result.getSearchTerms()
              .add(SearchFilterTerm.FromComparison(fieldName, fieldFilter, SearchFilterComparison.Equals));

        result.setType(type);

        return result;
    }

    public SearchFilterModel Clone()
    {
        var result = SearchFilterModel.Default(this.type);

        result.getSearchTerms()
              .addAll(this.searchTerms);

        return result;
    }

    public SearchFilterModel Chain(SearchFilterModel... searchFilters)
    {
        var result = SearchFilterModel.Default(this.type);

        for (var searchFilter : searchFilters)
        {
            result.getSearchTerms()
                  .addAll(searchFilter.searchTerms);
        }

        return result;
    }
}
