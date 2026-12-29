package YoutubeArchiverDatabase.model.service.search;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.ArrayList;
import java.util.List;

/// Model that describes the SearchFilter actual search parameters. These are serialized
/// and stored as JSON in the database table SearchFilter.
public class SearchFilterModel
{
    private Class<? extends YoutubeArchiverEntityBase> entityType;
    private List<SearchFilterTerm> searchTerms;

    @JsonCreator
    private SearchFilterModel()
    {
        this.searchTerms = new ArrayList<SearchFilterTerm>();
    }

    public Class<?> getEntityType()
    {
        return this.entityType;
    }
    public void setEntityType(Class<? extends YoutubeArchiverEntityBase> entityType)
    {
        this.entityType = entityType;
    }
    public List<SearchFilterTerm> getSearchTerms()
    {
        return this.searchTerms;
    }
    public void setSearchTerms(List<SearchFilterTerm> searchTerms)
    {
        this.searchTerms = searchTerms;
    }

    public static SearchFilterModel Default(Class<? extends YoutubeArchiverEntityBase> type)
    {
        var result = new SearchFilterModel();

        result.setEntityType(type);

        return result;
    }
    public static SearchFilterModel FromEquals(Class<? extends YoutubeArchiverEntityBase> type, String fieldName, Object fieldFilter)
    {
        var result = new SearchFilterModel();

        result.getSearchTerms()
              .add(SearchFilterTerm.FromComparison(fieldName, fieldFilter, SearchFilterComparison.Equals));

        result.setEntityType(type);

        return result;
    }

    public SearchFilterModel Clone()
    {
        var result = SearchFilterModel.Default(this.entityType);

        result.getSearchTerms()
              .addAll(this.searchTerms);

        return result;
    }

    public SearchFilterModel Chain(SearchFilterModel... searchFilters)
    {
        var result = SearchFilterModel.Default(this.entityType);

        for (var searchFilter : searchFilters)
        {
            result.getSearchTerms()
                  .addAll(searchFilter.searchTerms);
        }

        return result;
    }
}
