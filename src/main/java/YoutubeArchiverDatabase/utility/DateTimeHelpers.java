package YoutubeArchiverDatabase.utility;

import com.google.api.client.util.DateTime;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class DateTimeHelpers
{
    public static String IsoStandardDateTimeFormat = "yyyy-MM-dd HH:mm:ss";
    public static String IsoStandardTimeFormat = "HH:mm:ss";
    private static String DurationTimeFormat = "%1d:%2d:%3d";

    /// Formats date object using standard format string; and returns empty string on default.
    /// @param instant (ACCEPTS NULLS) Instant object
    /// @return Formatted text (or empty string on default)
    public static String FormatDate(Instant instant)
    {
        if (instant == null)
            return "";

        try
        {
            var formatter = DateTimeFormatter.ofPattern(IsoStandardDateTimeFormat)
                                             .withZone(ZoneOffset.UTC);

            return formatter.format(instant);
        }
        catch (Exception ex)
        {
            return "";
        }
    }

    /// Formats date object using standard format string; and returns empty string on default.
    /// @param localTime (ACCEPTS NULLS) Instant object
    /// @return Formatted text (or empty string on default)
    public static String FormatLocalTime(LocalTime localTime)
    {
        if (localTime == null)
            return "";

        try
        {
            var formatter = DateTimeFormatter.ofPattern(IsoStandardTimeFormat)
                                             .withZone(ZoneOffset.UTC);

            return formatter.format(localTime);
        }
        catch (Exception ex)
        {
            return "";
        }
    }

    /// Formats date object using standard format string; and returns empty string on default.
    /// @param timestamp (ACCEPTS NULLS) Instant object
    /// @return Formatted text (or empty string on default)
    public static String FormatTimestamp(Instant timestamp)
    {
        if (timestamp == null)
            return "";

        try
        {
            var formatter = DateTimeFormatter.ofPattern(IsoStandardTimeFormat)
                                             .withZone(ZoneOffset.UTC);

            return Timestamp.from(timestamp).toLocalDateTime().format(formatter);
        }
        catch (Exception ex)
        {
            return "";
        }
    }

    public static String FormatDuration(Duration duration)
    {
        if (duration == null)
            return "Unknown";

        long totalMillis = (long) duration.toMillis();

        if (totalMillis == 0)
            return "0 seconds";

        java.time.Duration d = java.time.Duration.ofMillis(totalMillis);

        long days = d.toDaysPart();
        int hours = d.toHoursPart();
        int minutes = d.toMinutesPart();
        int seconds = d.toSecondsPart();

        var parts = new ArrayList<String>();
        if (days > 0) parts.add(days + (days == 1 ? " Day" : " Days"));
        if (hours > 0) parts.add(hours + (hours == 1 ? " Hour" : " Hours"));
        if (minutes > 0) parts.add(minutes + (minutes == 1 ? " Minute" : " Minutes"));
        if (seconds > 0) parts.add(seconds + (seconds == 1 ? " Second" : " Seconds"));

        return String.join(", ", parts);
    }

    public static String FormatTimeDuration(Duration duration)
    {
        return String.format(DurationTimeFormat, duration.toHoursPart(), duration.toMinutesPart(), duration.toSecondsPart());
    }

    public static Instant ToInstant(DateTime dateTime)
    {
        // Epoch Milliseconds (UNIX timestamp long)
        var utcValue = dateTime.getValue();

        return Instant.ofEpochMilli(utcValue);
    }

    public static LocalTime ParseTime(String text)
    {
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Missing or invalid time string");

        try
        {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(IsoStandardTimeFormat, Locale.getDefault());
            return LocalTime.parse(text, formatter);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static Instant Parse(String text)
    {
        try
        {
            return Instant.parse(text);
        }
        catch (Exception e)
        {
            return null;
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
