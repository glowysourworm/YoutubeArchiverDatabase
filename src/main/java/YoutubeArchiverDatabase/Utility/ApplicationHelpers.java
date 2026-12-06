package YoutubeArchiverDatabase.Utility;

import YoutubeArchiverDatabase.Logging.ILogger;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Logging.SimpleLogger;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ApplicationHelpers
{
    private static ILogger<LogMessage> applicationLogger;

    /// Gets primary application logger
    public static ILogger<LogMessage> GetLogger()
    {
        if (ApplicationHelpers.applicationLogger == null)
            ApplicationHelpers.applicationLogger = new SimpleLogger<>();

        return ApplicationHelpers.applicationLogger;
    }

    /// Logs messsage with primary application logger
    public static void Log(LogMessage logMessage)
    {
        if (ApplicationHelpers.applicationLogger == null)
            ApplicationHelpers.applicationLogger = new SimpleLogger<>();

        ApplicationHelpers.applicationLogger.Log(logMessage);

        // -> Apply to console output
        System.out.println(logMessage.Message);
    }

    /// Gets current log from application logger
    public static List<LogMessage> GetLogs()
    {
        if (ApplicationHelpers.applicationLogger == null)
            ApplicationHelpers.applicationLogger = new SimpleLogger<>();

        return ApplicationHelpers.applicationLogger.GetLogs();
    }

    /// Returns working directory for the application as an absolute path
    /// @return Working directory as absolute path
    public static Path GetWorkingDirectory()
    {
        return Path.of("").toAbsolutePath();
    }

    /// Resolves path as either absolute; or relative. If it is relative the result path will be
    /// absolute with respect to the working directory.
    /// @param anyPath The path to resolve
    /// @return The resolved path (absolute)
    /// @throws IllegalArgumentException Argument path is not valid
    public static Path ResolvePath(String anyPath) throws IllegalArgumentException
    {
        if (anyPath == null || anyPath.isBlank())
            throw new IllegalArgumentException("Empty or invalid path");

        var path = Path.of(anyPath);

        // Absolute Path
        if (path.isAbsolute())
            return path;

        // Relative Path:  Resolve to working directory
        else
        {
            var workingDirectory = GetWorkingDirectory();

            return Path.of(workingDirectory.toString(), path.getFileName().toString());
        }
    }

    /// Deletes all files in a directory + (optionally) deletes the directory
    /// @param directory Directory to clear
    /// @param deleteDirectory Option to delete the actual directory
    /// @return true / false for success or failure
    public static boolean ClearDirectory(String directory, boolean deleteDirectory)
    {
        try
        {
            var directoryPath = Path.of(directory);
            var result = new AtomicReference<Boolean>();

            // Delete Existing Folder
            if (Files.exists(directoryPath))
            {
                // Delete Files
                Files.walk(directoryPath)
                        .forEach(path ->
                        {
                            try
                            {
                                if (!Files.isDirectory(path))
                                    Files.delete(path);
                            }
                            catch (Exception ex)
                            {
                                ex.printStackTrace();
                            }
                        });

                // Delete Directory
                Files.deleteIfExists(directoryPath);
            }

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }
    }

    /// Searches $PATH for executable full path
    /// @param executable Name of executable
    /// @return Resolved path to executable
    public static Path GetExecutablePath(String executable)
    {
        try
        {
            var paths = StringUtility.Split(System.getenv("PATH"),";", StringSplitOptions.RemoveEmptyEntries);

            for (var path : paths)
            {
                // Executable Path
                var absolutePath = Path.of(path, executable + ".exe");

                if (Files.exists(absolutePath))
                {
                    return absolutePath;
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }

    /// Creates a ProcessBuilder instance based on user's command line input. This will be
    /// a simple platform-specific shell in which to execute the command line:
    ///
    /// 1) Windows:  ping {url} -> cmd.exe /c ping {url}
    /// 2) Linux:    ls -a -> sh -c ls -a
    /// 3) Mac OS:   (same commands) (this is also assumed - unit tests should be made for each application runner)
    /// @param commandLine Command line of the actual command (not the shell)
    /// @return ProcessBuilder for the appropriate platform
    public static ProcessBuilder CreateProcessBuilder(String commandLine) throws Exception
    {
        // Typically this kind of constructor would throw some kind of exception.. but probably not
        // the way this class was built since Java's try-catch-with-resources was made for
        // that purpose.
        //
        var os = System.getProperty("os.name").toLowerCase();

        return switch (os)
        {
            // Windows
            case String s when s.contains("win") -> new ProcessBuilder("cmd.exe", "/c", commandLine);

            // Mac OS, Linux
            case String s when s.contains("mac") ||
                               s.contains("nix") ||
                               s.contains("nux") ||
                               s.contains("aix") -> new ProcessBuilder("sh", "-c", commandLine);
            default ->
                throw new Exception("Unknown operating system: " + os);
        };
    }

    /// Creates a jackson ObjectMapper with configuration set up for (mostly permissive / strict) usages. The default
    /// will return a mapper that "allows null primitives". Adding the allowTypeMismatch parameter lets most mapping
    /// through without throwing exceptions.
    /// @param allowTypeMismatch Set to (more permissive) allow type mismatches (without throwing exceptions)
    /// @return Mapper configured for use
    public static ObjectMapper CreateMapper(boolean allowTypeMismatch)
    {
        // Jackson:  Java <-> JSON API (premier Java JSON API; using tools v3.x.x)
        var mapper = new ObjectMapper();

        // no...THIS one will work.
        if (!allowTypeMismatch)
        {
            mapper = mapper.rebuild()
                    .configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false)
                    .build();
        }


        // no...THIS one will work:  We have missing properties in our class representation; and null primitives
        //                           must be configured by default.
        //
        else
        {
            mapper = mapper.rebuild()
                    .configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false)
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                    .configure(DeserializationFeature.FAIL_ON_INVALID_SUBTYPE, false)
                    .build();
        }

        return mapper;
    }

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
}
