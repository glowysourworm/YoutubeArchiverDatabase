package YoutubeArchiverDatabase.Utility;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class DateTimeHelpers
{
    public static String EuropeanStandardFormat = "yyyy-MM-dd HH:mm:ss";

    /// Formats date object using standard format string; and returns empty string on default.
    /// @param instant (ACCEPTS NULLS) Instant object
    /// @param formatString Format string
    /// @return Formatted text (or empty string on default)
    public static String FormatDate(Instant instant, String formatString, ZoneOffset offset)
    {
        if (instant == null)
            return "";

        try
        {
            var formatter = DateTimeFormatter.ofPattern(formatString)
                                             .withZone(offset);

            return formatter.format(instant);
        }
        catch (Exception ex)
        {
            return "";
        }
    }

    /// Returns timestamp for the UNIX string provided
    /// @param timestamp UNIX timestamp string (UTC) in micro-seconds
    /// @return Timestamp for the string; or defaults to null
    public static Instant ParseTimestamp_Microseconds(String timestamp)
    {
        try
        {
            // Get number of microseconds
            var microseconds = Long.parseLong(timestamp);
            var milliseconds = microseconds / 1000.0;

            return Instant.ofEpochMilli((long)milliseconds);
        }
        catch (Exception ex)
        {
            return null;
        }
    }

    /// Returns timestamp for the UNIX string provided
    /// @param timestamp UNIX timestamp string (UTC) in milli-seconds
    /// @return Timestamp for the string; or defaults to null
    public static Instant ParseTimestamp_Milliseconds(String timestamp)
    {
        try
        {
            // Get number of microseconds
            var milliseconds = Long.parseLong(timestamp);

            return Instant.ofEpochMilli((long)milliseconds);
        }
        catch (Exception ex)
        {
            return null;
        }
    }
}
