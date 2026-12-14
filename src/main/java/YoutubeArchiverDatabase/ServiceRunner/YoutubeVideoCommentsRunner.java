package YoutubeArchiverDatabase.ServiceRunner;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.List;

public class YoutubeVideoCommentsRunner extends YoutubeDownloaderRunner<List<Comment>, YoutubeDownloaderRequest>
{
    private static final String EXECUTE_COMMENTS_TEMPLATE = "--js-runtimes node --cookies-from-browser {browser} --remote-components ejs:github " +
                                                            "--write-info-json --write-comments --skip-download -o %(id)s {videoId}";

    private YoutubeDownloaderRequest request;

    /// Initializes the YoutubeVideoCommentsRunner with a working temp directory and shell
    /// for the current platform:  (see ApplicationHelpers for any platform-specific methods)
    ///
    /// @param configuration Application Configuration
    ///
    public YoutubeVideoCommentsRunner(YoutubeArchiverConfiguration configuration)
    {
        super(YoutubeDownloaderRunType.VideoComments, configuration);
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
    protected List<Comment> ProvideResult(Path executableTempDirectory, int exitCode)
    {
        try
        {
            var metadata = super.ParseDownloaderData_JSON(new TypeReference<YoutubeVideoMetadata>(){}, executableTempDirectory, this.request.videoId + ".info.json");

            if (metadata != null)
                return metadata.comments;

            else
            {
                ApplicationHelpers.Log(LogMessage.Error("Error parsing yt-dlp metadata file (for comments list)"));
                return null;
            }
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error parsing yt-dlp metadata file (for comments list)"));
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
        // Command Template:  Replace {videoId}
        //
        return EXECUTE_COMMENTS_TEMPLATE.replace("{videoId}", this.request.videoId)
                                        .replace("{browser}", this.request.browserType.toString().toLowerCase());
    }
}
