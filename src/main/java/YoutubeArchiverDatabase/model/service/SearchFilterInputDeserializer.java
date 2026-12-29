package YoutubeArchiverDatabase.model.service;

import YoutubeArchiverDatabase.database.annotation.SearchColumn;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.model.service.search.*;
import YoutubeArchiverDatabase.utility.DateTimeHelpers;
import YoutubeArchiverDatabase.utility.StringUtility;
import com.google.api.client.util.DateTime;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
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
            return BuildDefault(targetType);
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

        var model = SearchFilterModel.Default(targetType);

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
            model.getSearchTerms().add(ParseFilterOperand(input, SearchFilterBinaryOperator.NONE, targetType));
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

                model.getSearchTerms().add(leftTerm);

                if (rightTerm != null)
                    model.getSearchTerms().add(rightTerm);
            }
        }

        return model;
    }

    private SearchFilterModel BuildDefault(Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {
        return SearchFilterModel.Default(targetType);
    }

    private SearchFilterTerm BuildDefaultSearchTerm(String input, Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {
        var fields = targetType.getDeclaredFields();

        for (var field : fields)
        {
            var annotation = field.getAnnotation(SearchColumn.class);

            // Default Column!
            if (annotation != null && annotation.isSearchable() && annotation.isDefault())
            {
                return SearchFilterTerm.FromStringSearch(field.getName(), input);
            }
        }

        throw new Exception("No default column found for entity (see @DataColumn):  " + targetType.getSimpleName());
    }

    private SearchFilterTerm ParseFilterOperand(String operand, SearchFilterBinaryOperator operator, Class<? extends YoutubeArchiverViewBase> targetType) throws Exception
    {


        String fieldName = null;
        Object fieldFilter = null;
        SearchFilterFieldType fieldType = null;
        SearchFilterComparison fieldComparison = null;
        SearchFilterStringOperation fieldStringOperation = SearchFilterStringOperation.None;

        // Filter:  Check for fieldName:fieldFilter, then validate fieldFilter based on field type
        var filterField = FindFieldFilter(operand, targetType);

        if (filterField != null)
        {
            try
            {
                // rawFilter = fieldName:[some filter]
                var rawFilter = GetFieldFilter(filterField, operand);

                fieldName = filterField.getName();                              // Field Name:       "fieldName:[fieldFilter]"
                fieldType = GetFieldType(filterField);                          // Field Type:        field type of (field)
                fieldFilter = GetFilterObject(fieldType, operand);              // Field Filter:     "fieldName:[fieldFilter]" (comparison object)
                fieldComparison = GetFieldComparison(fieldType, rawFilter);     // Field Comparison: "fieldName:[< 5] (less than integer 5)" (LessThan)

                // TODO
                if (fieldType == SearchFilterFieldType.String)
                    fieldStringOperation = SearchFilterStringOperation.Like;
            }
            catch (Exception e)
            {
                return BuildDefaultSearchTerm(operand, targetType);
            }
        }
        else
        {
            return BuildDefaultSearchTerm(operand, targetType);
        }

        return SearchFilterTerm.From(operator, fieldType, fieldComparison, fieldStringOperation, fieldName, fieldFilter);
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

    private String GetFieldFilter(Field field, String fieldFilter)
    {
        return fieldFilter.replace(field.getName().toLowerCase(Locale.ROOT) + ":", "");
    }

    private Object GetFilterObject(SearchFilterFieldType fieldType, String typeValue) throws NumberFormatException, DateTimeParseException
    {
        switch (fieldType)
        {
            case Integer:
                return Integer.parseInt(typeValue);

            case Double:
                return Double.parseDouble(typeValue);

            case Long:
                return Long.parseLong(typeValue);

            case DateTime:
                return DateTimeHelpers.Parse(typeValue);

            case Duration:
                return Duration.parse(typeValue);

            case Timestamp:
                return LocalTime.parse(typeValue);

            case Boolean:
                return Boolean.parseBoolean(typeValue);

            case String:
                return typeValue;

            default:
                throw new IllegalArgumentException("Unknown field type: " + fieldType);
        }
    }

    private SearchFilterFieldType GetFieldType(Field filterField) throws Exception
    {
        if (filterField.getType() == DateTime.class)
            return SearchFilterFieldType.DateTime;

        else if (filterField.getType() == Instant.class)
            return SearchFilterFieldType.DateTime;

        else if (filterField.getType() == Duration.class)
            return SearchFilterFieldType.Duration;

        else if (filterField.getType() == LocalTime.class)
            return SearchFilterFieldType.Timestamp;

        else if (filterField.getType() == Double.class)
            return SearchFilterFieldType.Double;

        else if (filterField.getType() == Integer.class)
            return SearchFilterFieldType.Integer;

        else if (filterField.getType() == Long.class)
            return SearchFilterFieldType.Long;

        else if (filterField.getType() == Boolean.class)
            return SearchFilterFieldType.Boolean;

        else if (filterField.getType() == String.class)
            return SearchFilterFieldType.String;

        else
            throw new Exception("Unhandled filter type:  " + filterField.getType().getSimpleName());
    }

    private SearchFilterComparison GetFieldComparison(SearchFilterFieldType operator, String filterValue) throws Exception
    {
        switch (operator)
        {
            case Boolean:
            case String:
                return SearchFilterComparison.None;

            case Integer:
            case Double:
            case Long:
            case DateTime:
            case Duration:
            case Timestamp:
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
