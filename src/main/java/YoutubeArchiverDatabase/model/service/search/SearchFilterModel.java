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
    private int pageNumber;
    private int pageSize;
    private boolean usePaging;

    @JsonCreator
    private SearchFilterModel()
    {
        this.searchTerms = new ArrayList<SearchFilterTerm>();
        this.pageNumber = 1;
        this.pageSize = 50;
        this.usePaging = false;
    }

    public Class<? extends YoutubeArchiverEntityBase> getEntityType()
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
    public int getPageNumber()
    {
        return this.pageNumber;
    }
    public void setPageNumber(int pageNumber)
    {
        this.pageNumber = pageNumber;
    }
    public int getPageSize()
    {
        return this.pageSize;
    }
    public void setPageSize(int pageSize)
    {
        this.pageSize = pageSize;
    }
    public boolean isUsePaging()
    {
        return this.usePaging;
    }
    public void setUsePaging(boolean usePaging)
    {
        this.usePaging = usePaging;
    }

    public static SearchFilterModel Default(Class<? extends YoutubeArchiverEntityBase> type)
    {
        var result = new SearchFilterModel();

        result.setEntityType(type);

        return result;
    }
    public static SearchFilterModel FromEquals(Class<? extends YoutubeArchiverEntityBase> type, String fieldName, Object fieldFilter)
    {
        return FromEquals(type, fieldName, fieldFilter, 1, 50, false);
    }

    public static SearchFilterModel FromEquals(Class<? extends YoutubeArchiverEntityBase> type, String fieldName,
                                               Object fieldFilter, int pageNumber, int pageSize, boolean usePaging)
    {
        var result = new SearchFilterModel();

        result.getSearchTerms()
              .add(SearchFilterTerm.FromComparison(fieldName, fieldFilter, SearchFilterComparison.Equals));

        result.setEntityType(type);
        result.setPageNumber(pageNumber);
        result.setPageSize(pageSize);
        result.setUsePaging(usePaging);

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
            if (searchFilter.getEntityType() != this.entityType)
                throw new IllegalArgumentException("Cannot chain search filters of differing entity types");

            result.getSearchTerms()
                  .addAll(searchFilter.searchTerms);
        }

        return result;
    }
}
