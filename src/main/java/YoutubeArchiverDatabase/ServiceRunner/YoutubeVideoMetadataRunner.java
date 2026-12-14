package YoutubeArchiverDatabase.ServiceRunner;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;

public class YoutubeVideoMetadataRunner extends YoutubeDownloaderRunner<YoutubeVideoMetadata, YoutubeDownloaderRequest>
{
    private static final String EXECUTE_METADATA_TEMPLATE = "--js-runtimes node --cookies-from-browser {browser} --remote-components ejs:github " +
                                                            "--write-info-json {options} --skip-download -o %(id)s {videoId}";

    private YoutubeDownloaderRequest request;

    /// Initializes the YoutubeCommentRunner with a working temp directory and shell
    /// for the current platform:  (see ApplicationHelpers for any platform-specific methods)
    ///
    /// @param configuration Application Configuration
    ///
    public YoutubeVideoMetadataRunner(YoutubeArchiverConfiguration configuration)
    {
        super(YoutubeDownloaderRunType.VideoMetadata, configuration);
    }

    @Override
    public void Initialize(YoutubeDownloaderRequest initializationData)
    {
        this.request = initializationData;
    }

    @Override
    public void ReInitialize(YoutubeDownloaderRequest initializationData)
    {
        this.request = initializationData;
    }

    @Override
    public boolean IsInitialized()
    {
        return this.request != null;
    }

    /// Exposed function to allow derived classes to parse and return the result after
    /// run has complete.
    ///
    /// @param executableTempDirectory Temp directory for the run data
    /// @param exitCode                Exit code of the application
    /// @return The result of the shell operation
    @Override
    protected YoutubeVideoMetadata ProvideResult(Path executableTempDirectory, int exitCode)
    {
        try
        {
            return super.ParseDownloaderData_JSON(new TypeReference<YoutubeVideoMetadata>(){}, executableTempDirectory, this.request.videoId + ".info.json");
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error parsing metadata", e));
            return null;
        }
    }

    /// Required function to retrieve the command line for the shell command from a
    /// derived class. This should exclude the executable name.
    ///
    /// @param executableTempDirectory Temp directory for the run data
    /// @return Complete command line (excluding the executable name)
    @Override
    protected String GetCommandLineArguments(Path executableTempDirectory)
    {
        var options = "";

        if (this.request.includeMetadataComments)
            options += " --write-comments ";

        if ( this.request.includeMetadataDescription)
            options += " --write-description ";

        if (this.request.includeMetadataSubtitles)
            options += " --write-subs ";

        // Command Template:  Replace {videoId}
        //
        return EXECUTE_METADATA_TEMPLATE.replace("{videoId}", this.request.videoId)
                                        .replace("{options}", options)
                                        .replace("{browser}", this.request.browserType.toString().toLowerCase());
    }
}
