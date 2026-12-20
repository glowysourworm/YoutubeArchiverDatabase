package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.DataColumn;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Utility.StringUtility;
import com.google.api.client.util.DateTime;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

public class SearchFilterInputDeserializer
{
    private final String AND_CONDITIONAL_SPLITTER = " AND ";
    private final String OR_CONDITIONAL_SPLITTER = " OR ";

    private final String IS_BETWEEN_PARENS_REGEX = "([^\"]*)";

    public SearchFilterInputDeserializer()
    {
    }
    public SearchFilterModel Deserialize(String input, Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {
        if (input == null ||  input.isBlank())
        {
            return BuildDefault(input, targetType);
        }

        // Separate into operands
        var regex = Pattern.compile(IS_BETWEEN_PARENS_REGEX);
        var betweenParens = regex.matcher(input);

        var andRegex = Pattern.compile(AND_CONDITIONAL_SPLITTER);
        var orRegex = Pattern.compile(OR_CONDITIONAL_SPLITTER);

        var andResult = andRegex.matcher(input);
        var orResult = orRegex.matcher(input);

        var andOperators = new ArrayList<MatchResult>();
        var orOperators = new ArrayList<MatchResult>();
        var operators = new ArrayList<MatchResult>();

        var model = new SearchFilterModel();

        // Filter out results between parens
        for (var result : betweenParens.results().toList())
        {
            // "something ... AND ... something else"
            for (var and : andResult.results().toList())
            {
                var contained = (and.start() >= result.start() && and.start() <= result.end()) ||
                                (and.end() >= result.start() && and.end() <= result.end());

                if (!contained)
                {
                    andOperators.add(and);
                    operators.add(and);
                }

            }

            // "something ... OR ... something else"
            for (var or : orResult.results().toList())
            {
                var contained = (or.start() >= result.start() && or.start() <= result.end()) ||
                                (or.end() >= result.start() && or.end() <= result.end());

                if (!contained)
                {
                    orOperators.add(or);
                    operators.add(or);
                }
            }
        }

        // No Operators
        if (operators.isEmpty())
        {
            // Single Search Term
            model.searchTerms.add(ParseFilterOperand(input,SearchFilterBinaryOperator.NONE, targetType));
        }
        else
        {
            // Operators
            for (var operator : operators.stream().sorted((x, y) -> Integer.compare(x.start(), y.start())).toList())
            {
                // Binary Operator  (AND, OR, NONE)
                var binaryOperator = orOperators.contains(operator) ? SearchFilterBinaryOperator.OR :
                                     andOperators.contains(operator) ? SearchFilterBinaryOperator.AND : SearchFilterBinaryOperator.NONE;

                // Parse Operands
                var termPair = input.substring(operator.start(), operator.end());

                var operands = binaryOperator == SearchFilterBinaryOperator.OR ? StringUtility.Split(termPair, OR_CONDITIONAL_SPLITTER) :
                               binaryOperator == SearchFilterBinaryOperator.AND ? StringUtility.Split(termPair, AND_CONDITIONAL_SPLITTER) :
                               new String[]{input};

                // NON-CASE-SENSITIVE (parse substring)
                var leftOperand = operands[0].toLowerCase(Locale.ROOT);
                var rightOperand = operands.length > 1 ? operands[1].toLowerCase(Locale.ROOT) : null;

                var leftTerm = ParseFilterOperand(leftOperand, binaryOperator, targetType);
                var rightTerm = rightOperand != null ? ParseFilterOperand(rightOperand, binaryOperator, targetType) : null;

                model.searchTerms.add(leftTerm);

                if (rightTerm != null)
                    model.searchTerms.add(rightTerm);
            }
        }

        return model;
    }

    private SearchFilterModel BuildDefault(String input, Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {
        var result = new SearchFilterModel();
        var searchTerm = BuildDefaultSearchTerm(input, targetType);

        // Entity Type
        result.entityType = targetType;

        // Default Term
        result.searchTerms.add(searchTerm);

        return result;
    }

    private SearchFilterTerm BuildDefaultSearchTerm(String input, Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {
        var fields = targetType.getDeclaredFields();

        for (var field : fields)
        {
            var annotation = field.getAnnotation(DataColumn.class);

            // Default Column!
            if (annotation != null && annotation.isDefaultSearch())
            {
                var searchTerm = new SearchFilterTerm();
                var defaultInput = input == null ? "" : input;

                searchTerm.fieldName = field.getName();
                searchTerm.rawString = defaultInput;
                searchTerm.fieldFilter = defaultInput;
                searchTerm.fieldOperation = GetFieldOperator(field);
                searchTerm.fieldComparison = SearchFilterComparison.None;
                searchTerm.binaryOperation = SearchFilterBinaryOperator.NONE;

                return searchTerm;
            }
        }

        throw new Exception("No default column found for entity (see @DataColumn):  " + targetType.getSimpleName());
    }



    private SearchFilterTerm ParseFilterOperand(String operand, SearchFilterBinaryOperator operator, Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {
        var result = new SearchFilterTerm();

        // Raw String
        result.rawString = operand;

        // Binary Operator  (AND, OR, NONE)
        result.binaryOperation = operator;

        // Filter:  Check for fieldName:fieldFilter, then validate fieldFilter based on field type
        var filterField = FindFieldFilter(operand, targetType);

        if (filterField != null)
        {
            result.fieldName = filterField.getName();
            result.fieldFilter = operand.replace(filterField.getName().toLowerCase(Locale.ROOT) + ":", "");
            result.fieldOperation = GetFieldOperator(filterField);
            result.fieldComparison = GetFieldComparison(result.fieldOperation, result.fieldFilter);
        }
        else
        {
            return BuildDefaultSearchTerm(operand, targetType);
        }

        return result;
    }

    private Field FindFieldFilter(String input, Class<? extends YoutubeArchiverViewBase> targetType)
    {
        var cleanedInput = input.trim().toLowerCase(Locale.ROOT);

        for (var field : targetType.getFields())
        {
            // Just check for this at the beginning of the (trimmed) string
            var pattern = field.getName() + ":";

            if (cleanedInput.startsWith(pattern.toLowerCase(Locale.ROOT)))
                return field;
        }

        return null;
    }

    private SearchFilterFieldOperator GetFieldOperator(Field filterField) throws Exception
    {
        if (filterField.getType() == DateTime.class)
            return SearchFilterFieldOperator.DateComparison;

        else if (filterField.getType() == Instant.class)
            return SearchFilterFieldOperator.DateComparison;

        else if (filterField.getType() == Duration.class)
            return SearchFilterFieldOperator.TimeComparison;

        else if (filterField.getType() == LocalTime.class)
            return SearchFilterFieldOperator.TimeComparison;

        else if (filterField.getType() == Double.class)
            return SearchFilterFieldOperator.NumberComparison;

        else if (filterField.getType() == Float.class)
            return SearchFilterFieldOperator.NumberComparison;

        else if (filterField.getType() == Integer.class)
            return SearchFilterFieldOperator.NumberComparison;

        else if (filterField.getType() == Long.class)
            return SearchFilterFieldOperator.NumberComparison;

        else if (filterField.getType() == Boolean.class)
            return SearchFilterFieldOperator.Boolean;

        else if (filterField.getType() == String.class)
            return SearchFilterFieldOperator.StringFilter;

        else
            throw new Exception("Unhandled filter type:  " + filterField.getType().getSimpleName());
    }

    private SearchFilterComparison GetFieldComparison(SearchFilterFieldOperator operator, String filterValue) throws Exception
    {
        switch (operator)
        {
            case None:
            case Boolean:
            case StringFilter:
                return SearchFilterComparison.None;

            case NumberComparison:
            case DateComparison:
            case TimeComparison:
            {
                if (filterValue == null ||
                    filterValue.isBlank())
                    return SearchFilterComparison.None;

                if (filterValue.trim().startsWith("="))
                    return SearchFilterComparison.Equals;

                if (filterValue.trim().startsWith("<="))
                    return SearchFilterComparison.LessThanOrEqual;

                if (filterValue.trim().startsWith(">="))
                    return SearchFilterComparison.GreaterThanOrEqual;

                if (filterValue.trim().startsWith("<"))
                    return SearchFilterComparison.LessThan;

                if (filterValue.trim().startsWith(">"))
                    return SearchFilterComparison.GreaterThan;

                return SearchFilterComparison.None;
            }
            default:
                throw new Exception("Unhandled search filter comparison:  " + operator);
        }
    }
}
