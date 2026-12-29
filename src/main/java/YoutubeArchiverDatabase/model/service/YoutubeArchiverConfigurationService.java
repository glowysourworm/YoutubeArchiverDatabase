package YoutubeArchiverDatabase.model.service;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.utility.ApplicationHelpers;
import YoutubeArchiverDatabase.utility.ApplicationLog;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class YoutubeArchiverConfigurationService
{
    /// Primary configuration file for the application (user-end)
    private final static String CONFIGURATION_FILE = "youtube-archiver.json";
    private final static String CONFIGURATION_YOUTUBE_DATA_DIR_DEFAULT = "youtube-data";

    private Path configurationFile;

    public YoutubeArchiverConfigurationService(final String configurationFile)
    {
        // Validate
        var file = (configurationFile == null || configurationFile.isBlank()) ? CONFIGURATION_FILE : configurationFile;

        // Resolve (relative -> absolute)
        this.configurationFile = ApplicationHelpers.ResolvePath(file);
    }

    public YoutubeArchiverConfiguration Open()
    {
        // Read Configuration
        try (var fileBuffer = new FileReader(this.configurationFile.toString()))
        {
            ApplicationLog.System().Info("Reading Configuration File:  " + this.configurationFile.toString()).Publish();

            // Create Mapper
            var mapper = ApplicationHelpers.CreateMapper(false);

            var fileContents = fileBuffer.readAllAsString();

            // Read Configuration (local)
            YoutubeArchiverConfiguration configuration = mapper.reader()
                                                               .forType(YoutubeArchiverConfiguration.class)
                                                               .readValue(fileContents);
            // Defaults
            if (configuration.youtubeDataDirectory == null || configuration.youtubeDataDirectory.isBlank())
            {
                configuration.youtubeDataDirectory = CONFIGURATION_YOUTUBE_DATA_DIR_DEFAULT;
                ApplicationLog.System()
                              .Error("Youtube Data Directory (not found):  defaulting to %1s")
                              .FormatWith(configuration.youtubeDataDirectory)
                              .Publish();
            }

            // Service Runner Defaults:  The configuration service runner types have to be loaded after
            //                           the entity service is initialized

            // Data Directories:  youtubeDataDirectory
            var youtubeDataDirectory = ApplicationHelpers.ResolvePath(configuration.youtubeDataDirectory);

            if (!Files.exists(youtubeDataDirectory))
                Files.createDirectory(youtubeDataDirectory);

            configuration.youtubeDataDirectory = youtubeDataDirectory.toString();

            return configuration;
        }
        catch (IOException e)
        {
            ApplicationLog.System().Error("Error reading configuration: " + this.configurationFile, e).Publish();
            ApplicationLog.System().Info("Default configuration loaded").Publish();

            // Default Configuration
            return new YoutubeArchiverConfiguration();
        }
    }

    /// Saves configuration to specified file
    /// @param configuration Application configuration
    public boolean Save(YoutubeArchiverConfiguration configuration)
    {
        try
        {
            // Create Mapper
            var mapper = ApplicationHelpers.CreateMapper(false);

            // Read Configuration (local)
            mapper.writer()
                  .forType(YoutubeArchiverConfiguration.class)
                  .writeValue(this.configurationFile, configuration);

            return true;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error writing to configuration file:  " + this.configurationFile.toString(), e).Publish();
            return false;
        }
    }
}
