package YoutubeArchiverDatabase.Model;

public class SearchFilterTerm
{
    // Search / Filter: The search filter lists terms with the following format
    //
    //                  [field]:[filter] (AND / OR) [field]:[filter] ...
    //
    //                  This must be translated into SQL syntax; and applied to
    //                  entities or views.
    //

    public SearchFilterBinaryOperator binaryOperation;
    public SearchFilterFieldOperator fieldOperation;
    public SearchFilterComparison fieldComparison;

    public String fieldName;
    public String fieldFilter;
    public String rawString;

    public SearchFilterTerm()
    {
        this.binaryOperation = SearchFilterBinaryOperator.NONE;
        this.fieldOperation = SearchFilterFieldOperator.None;
        this.fieldComparison = SearchFilterComparison.None;
        this.fieldName = "";
        this.fieldFilter = "";
    }
}
