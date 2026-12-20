package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Model.SearchFilterModel;
import YoutubeArchiverDatabase.Model.SearchFilterTerm;
import YoutubeArchiverDatabase.Utility.DateTimeHelpers;

/// Component that creates SQL from <code>SearchFilterModel</code> for full search support
/// for the entity lists and auto-completes
public class SearchFilterSqlSerializer
{
    private final String NUMBER_COMPARISON_LESSTHAN = "%1s < %2s";
    private final String NUMBER_COMPARISON_LESSTHANOREQUAL = "%1s <= %2s";
    private final String NUMBER_COMPARISON_GREATERTHAN = "%1s > %2s";
    private final String NUMBER_COMPARISON_GREATERTHANOREQUAL = "%1s >= %2s";
    private final String NUMBER_COMPARISON_EQUAL = "%1s = %2s";

    // LocalTime (String.format) -> %1$tH:%1$tM:%1$tS  (1 = argument index, $tH (hours), $tM (minutes), $tS (seconds))
    //
    private final String TIME_COMPARISON_LESSTHAN = "%1s < %2$tH:%2$tM:%2$tS";
    private final String TIME_COMPARISON_LESSTHANOREQUAL = "%1s <= %2$tH:%2$tM:%2$tS";
    private final String TIME_COMPARISON_GREATERTHAN = "%1s > %2$tH:%2$tM:%2$tS";
    private final String TIME_COMPARISON_GREATERTHANOREQUAL = "%1s >= %2$tH:%2$tM:%2$tS";
    private final String TIME_COMPARISON_EQUAL = "%1s = %2$tH:%2$tM:%2$tS";

    // DateTime (String.format) -> "%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS"
    //
    private final String DATETIME_COMPARISON_LESSTHAN = "%1s < %2$tY-%2$tm-%2$td %2$tH:%2$tM:%2$tS";
    private final String DATETIME_COMPARISON_LESSTHANOREQUAL = "%1s <= %2$tY-%2$tm-%2$td %2$tH:%2$tM:%2$tS";
    private final String DATETIME_COMPARISON_GREATERTHAN = "%1s > %2$tY-%2$tm-%2$td %2$tH:%2$tM:%2$tS";
    private final String DATETIME_COMPARISON_GREATERTHANOREQUAL = "%1s >= %2$tY-%2$tm-%2$td %2$tH:%2$tM:%2$tS";
    private final String DATETIME_COMPARISON_EQUAL = "%1s = %2$tY-%2$tm-%2$td %2$tH:%2$tM:%2$tS";

    public SearchFilterSqlSerializer()
    {
    }

    /// Creates where clause for SQL query from the provided filter
    /// @param filter Filter model created from search front-end + <code>SearchFilterInputDeserializer</code>
    /// @return The SQL where clause for this filter - which should match the entity type.
    public String Serialize(SearchFilterModel filter)
    {
        var query = "";

        for (var term : filter.searchTerms)
        {
            if (term.fieldName == null ||
                term.fieldFilter == null ||
                term.fieldName.isBlank() ||
                term.fieldFilter.isBlank())
                continue;

            var sqlTerm = CreateSqlTerm(term);

            if (sqlTerm == null ||
                sqlTerm.isBlank())
            {
                continue;
            }

            query += sqlTerm;
        }

        return query;
    }
    private String CreateSqlTerm(SearchFilterTerm term)
    {
        // Procedure:  Analyze Term (term list simply adds together)
        //
        // 1) Is there a binary operation?
        //    -> Yes:  Must have a binary operator (AND / OR)
        //    -> No:   Serialize
        //
        // 2) Apply Field Operator (this is a Unary operation on the operand) (this is also based on type)
        // 3) Apply Binary Operator (add "AND" or "OR" to add on next term)
        //

        // Create WHERE Clause:
        var sql = "";
        var sqlTerm = "";

        switch (term.fieldOperation)
        {
            case None:
                break;
            case NumberComparison:
                sqlTerm = CreateNumberComparison(term);
                break;
            case DateComparison:
                sqlTerm = CreateDateTimeComparison(term);
                break;
            case TimeComparison:
                sqlTerm = CreateTimeComparison(term);
                break;
            case Boolean:
                sqlTerm = String.format("%1s = %2s", term.fieldName, term.fieldFilter);
                break;
            case StringFilter:
                // Format escape %%%2s%% left a space in front of the term
                sqlTerm = String.format("%1s LIKE '%2s'", term.fieldName, "%" + term.fieldFilter + "%");
                break;
            default:
                throw new  IllegalArgumentException("Unhandled search filter field operation type");
        }

        // Error
        if (sqlTerm == null ||
            sqlTerm.isBlank())
            return null;

        switch (term.binaryOperation)
        {
            case NONE:
            {
                sql = sqlTerm;
            }
            break;
            case AND:
            case OR:
            {
                sql = sqlTerm + String.format(" %1s ", term.binaryOperation);
            }
            break;

            default:
                throw new IllegalArgumentException("Unhandled SearchFilterTerm");
        }

        return sql;
    }

    private String CreateNumberComparison(SearchFilterTerm term)
    {
        switch (term.fieldComparison)
        {
            case LessThan:
                return String.format(NUMBER_COMPARISON_LESSTHAN, term.fieldName, term.fieldFilter);
            case LessThanOrEqual:
                return String.format(NUMBER_COMPARISON_LESSTHANOREQUAL, term.fieldName, term.fieldFilter);
            case None:
            case Equals:
            {
                return String.format(NUMBER_COMPARISON_EQUAL, term.fieldName, term.fieldFilter);
            }
            case GreaterThan:
                return String.format(NUMBER_COMPARISON_GREATERTHAN, term.fieldName, term.fieldFilter);
            case GreaterThanOrEqual:
                return String.format(NUMBER_COMPARISON_GREATERTHANOREQUAL, term.fieldName, term.fieldFilter);
            default:
                throw new  IllegalArgumentException("Unhandled search filter comparison type");
        }
    }
    private String CreateTimeComparison(SearchFilterTerm term)
    {
        var fieldValue = DateTimeHelpers.ParseTime(term.fieldFilter);

        if (fieldValue == null)
            return null;

        switch (term.fieldComparison)
        {
            case LessThan:
                return String.format(TIME_COMPARISON_LESSTHAN, term.fieldName, fieldValue);
            case LessThanOrEqual:
                return String.format(TIME_COMPARISON_LESSTHANOREQUAL, term.fieldName, fieldValue);
            case None:
            case Equals:
            {
                return String.format(TIME_COMPARISON_EQUAL, term.fieldName, fieldValue);
            }
            case GreaterThan:
                return String.format(TIME_COMPARISON_GREATERTHAN, term.fieldName, fieldValue);
            case GreaterThanOrEqual:
                return String.format(TIME_COMPARISON_GREATERTHANOREQUAL, term.fieldName, fieldValue);
            default:
                throw new  IllegalArgumentException("Unhandled search filter comparison type");
        }
    }
    private String CreateDateTimeComparison(SearchFilterTerm term)
    {
        var fieldValue = DateTimeHelpers.Parse(term.fieldFilter);

        if (fieldValue == null)
            return null;

        switch (term.fieldComparison)
        {
            case LessThan:
                return String.format(DATETIME_COMPARISON_LESSTHAN, term.fieldName, fieldValue);
            case LessThanOrEqual:
                return String.format(DATETIME_COMPARISON_LESSTHANOREQUAL, term.fieldName, fieldValue);
            case None:
            case Equals:
            {
                return String.format(DATETIME_COMPARISON_EQUAL, term.fieldName, fieldValue);
            }
            case GreaterThan:
                return String.format(DATETIME_COMPARISON_GREATERTHAN, term.fieldName, fieldValue);
            case GreaterThanOrEqual:
                return String.format(DATETIME_COMPARISON_GREATERTHANOREQUAL, term.fieldName, fieldValue);
            default:
                throw new  IllegalArgumentException("Unhandled search filter comparison type");
        }
    }
}
