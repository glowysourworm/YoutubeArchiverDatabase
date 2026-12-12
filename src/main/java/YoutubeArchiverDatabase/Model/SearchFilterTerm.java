package YoutubeArchiverDatabase.Model;

public class SearchFilterTerm
{
    // Search / Filter: The three enumerations show what this term will do
    //                  when it is evaluated. The field will then be filtered
    //                  accordingly.
    //
    //                  This must be translated into SQL syntax; and so will
    //                  be done at a later date. The skeleton of it will be
    //                  put for the front end and service design.
    //

    public SearchFilterTerm leftOperand;
    public SearchFilterTerm rightOperand;

    public SearchFilterBinaryOperator binaryOperation;
    public SearchFilterFieldOperator fieldOperation;
    public SearchFilterComparison fieldComparison;

    public String fieldName;
    public String fieldFilter;

    public SearchFilterTerm()
    {
        this.binaryOperation = SearchFilterBinaryOperator.NONE;
        this.fieldOperation = SearchFilterFieldOperator.None;
        this.fieldComparison = SearchFilterComparison.None;
        this.leftOperand = new SearchFilterTerm();
        this.rightOperand = new SearchFilterTerm();
        this.fieldName = "";
        this.fieldFilter = "";
    }
}
