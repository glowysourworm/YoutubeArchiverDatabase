package YoutubeArchiverDatabase.Service.ServiceModel;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;

public class SearchFilterTerm
{
    // Search / Filter: The search filter lists terms with the following format
    //
    //                  [field]:[filter] (AND / OR) [field]:[filter] ...
    //
    //                  This must be translated into SQL syntax; and applied to
    //                  entities or views.
    //

    public final SearchFilterBinaryOperator binaryOperation;
    public final SearchFilterFieldType fieldType;
    public final SearchFilterComparison fieldComparison;
    public final SearchFilterStringOperation stringOperation;

    public final String fieldName;
    public final Object fieldFilter;

    private SearchFilterTerm(SearchFilterBinaryOperator binaryOperation,
                             SearchFilterFieldType fieldType,
                             SearchFilterComparison fieldComparison,
                             SearchFilterStringOperation stringOperation,
                             String fieldName,
                             Object fieldFilter)
    {
        this.binaryOperation = binaryOperation;
        this.fieldType = fieldType;
        this.fieldComparison = fieldComparison;
        this.fieldName = fieldName;
        this.fieldFilter = fieldFilter;
        this.stringOperation = stringOperation;
    }

    /// Creates a comparison query looking for the value of a field
    public static SearchFilterTerm FromComparison(String fieldName,
                                                  Object fieldValue,
                                                  SearchFilterComparison comparison)
    {
        if (fieldName == null ||  fieldName.isBlank() || fieldValue == null)
            throw new IllegalArgumentException("Invalid Search Filter Arguments");

        return new SearchFilterTerm(SearchFilterBinaryOperator.NONE,
                                    GetFieldType(fieldValue),
                                    SearchFilterComparison.Equals,
                                    SearchFilterStringOperation.Equals,
                                    fieldName,
                                    fieldValue);
    }

    /// Creates a query looking for a LIKE in the where clause (searches for a substring - non-case-sensitive)
    public static SearchFilterTerm FromStringSearch(String fieldName, String fieldValue)
    {
        return new SearchFilterTerm(SearchFilterBinaryOperator.NONE,
                                    SearchFilterFieldType.String,
                                    SearchFilterComparison.None,
                                    SearchFilterStringOperation.Like,
                                    fieldName,
                                    fieldValue);
    }

    /// Creates a comparison query looking for the value of a field
    public static SearchFilterTerm FromEquals(String fieldName, Boolean fieldValue)
    {
        if (fieldName == null ||  fieldName.isBlank() || fieldValue == null)
            throw new IllegalArgumentException("Invalid Search Filter Arguments");

        return new SearchFilterTerm(SearchFilterBinaryOperator.NONE,
                                    GetFieldType(fieldValue),
                                    SearchFilterComparison.Equals,
                                    SearchFilterStringOperation.Equals,
                                    fieldName,
                                    fieldValue);
    }

    public static SearchFilterTerm From(SearchFilterBinaryOperator binaryOperation,
                                        SearchFilterFieldType fieldType,
                                        SearchFilterComparison fieldComparison,
                                        SearchFilterStringOperation stringOperation,
                                        String fieldName,
                                        Object fieldFilter)
    {
        return new SearchFilterTerm(binaryOperation, fieldType, fieldComparison, stringOperation, fieldName, fieldFilter);
    }

    private static SearchFilterFieldType GetFieldType(Object fieldValue)
    {
        if (fieldValue.getClass() == Integer.class)
            return SearchFilterFieldType.Integer;

        else if (fieldValue.getClass() == Double.class)
            return SearchFilterFieldType.Double;

        else if (fieldValue.getClass() == Long.class)
            return SearchFilterFieldType.Long;

        else if (fieldValue.getClass() == Instant.class)
            return SearchFilterFieldType.DateTime;

        else if (fieldValue.getClass() == LocalTime.class)
            return SearchFilterFieldType.Timestamp;

        else if (fieldValue.getClass() == Duration.class)
            return SearchFilterFieldType.Duration;

        else if (fieldValue.getClass() == Boolean.class)
            return SearchFilterFieldType.Boolean;

        else if (fieldValue.getClass() == String.class)
            return SearchFilterFieldType.String;

        else
            throw new IllegalArgumentException("Unhandled search fitler field type:  " + fieldValue.getClass().getSimpleName());
    }
}
