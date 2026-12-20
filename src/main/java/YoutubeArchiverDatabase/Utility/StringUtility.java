package YoutubeArchiverDatabase.Utility;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.regex.Pattern;

/// String utility that removes implicit regex from the standard String.split(...).
public final class StringUtility
{
    /// Trims the string with ellipsis added if it is too small
    /// @param text The string
    /// @param maxLength Total max length (including ellipsis)
    /// @return Truncated string
    public static String Truncate(String text, int maxLength)
    {
        if (text == null)
            throw new IllegalArgumentException("Invalid or null string:  StringUtility.Truncate");

        if (maxLength <= 3)
            throw new IllegalArgumentException("Invalid max length (must be greater than 3):  StringUtility.Truncate");

        var clean = text.strip();

        if (clean.length() <= (maxLength - 3))
            return clean;

        return clean.substring(0, maxLength - 3) + "...";
    }

    public static String[] Split(String theString, char character)
    {
        return SplitImpl(theString, String.valueOf(character), null, EnumSet.of(StringSplitOptions.None));
    }
    public static String[] Split(String theString, char character, StringSplitOptions options)
    {
        return SplitImpl(theString, String.valueOf(character),null,  EnumSet.of(options));
    }
    public static String[] Split(String theString, char character, EnumSet<StringSplitOptions> options)
    {
        return SplitImpl(theString, String.valueOf(character),null,  options);
    }
    public static String[] Split(String theString, String separator)
    {
        return SplitImpl(theString, separator, null,  EnumSet.of(StringSplitOptions.None));
    }
    public static String[] Split(String theString, String separator, StringSplitOptions options)
    {
        return SplitImpl(theString, separator,null,  EnumSet.of(options));
    }
    public static String[] Split(String theString, String separator, EnumSet<StringSplitOptions> options)
    {
        return SplitImpl(theString, separator, null, options);
    }
    public static String[] Split(String theString, String separator, String regexConditional, EnumSet<StringSplitOptions> options)
    {
        return SplitImpl(theString, separator, regexConditional, options);
    }
    private static String[] SplitImpl(String theString, String separator, String regexConditional, EnumSet<StringSplitOptions> options)
    {
        if (theString == null)
            throw new NullPointerException("StringUtility.Split, input string was null");

        if (theString.isEmpty())
            return new String[]{theString};

        // Escapes the string to a regex literal
        var regexSeparator = Pattern.quote(separator);

        // Options:  None
        if (options.contains(StringSplitOptions.None) &&
            options.size() == 1)
            return theString.split(regexSeparator);

        // Process Result
        var splitResult = theString.split(regexSeparator);
        var result = new ArrayList<String>(List.of(splitResult));

        for (int index = result.size() - 1; index >= 0; index--)
        {
            // Conditional:  User Provided Condition
            if (regexConditional != null &&
               !result.get(index).matches(regexConditional))
            {
                result.remove(index);
                continue;
            }

            // Options:  TrimEnds
            if (options.contains(StringSplitOptions.TrimEnds))
                result.set(index, result.get(index).trim());

            // Options:  Remove Empty Entries
            if (options.contains(StringSplitOptions.RemoveEmptyEntries) &&
                result.get(index).isBlank())
                result.remove(index);
        }

        return result.toArray(String[]::new);
    }
}
