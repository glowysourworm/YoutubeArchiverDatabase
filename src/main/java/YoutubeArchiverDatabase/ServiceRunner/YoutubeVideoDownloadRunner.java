package YoutubeArchiverDatabase.ServiceRunner;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

import java.nio.file.Path;

public class YoutubeVideoDownloadRunner extends YoutubeDownloaderRunner<Path, YoutubeDownloaderRequest>
{
    // Format Cap Example:  -f "bv*[height<=1080]+ba/b[height<=1080]" --merge-output-format mp4

    private static final String EXECUTE_VIDEO_DOWNLOAD_TEMPLATE = "--js-runtimes node --cookies-from-browser {browser} --remote-components ejs:github " +
                                                                  "--write-info-json {videoId}";

    private YoutubeDownloaderRequest request;

    /// Initializes the YoutubeCommentRunner with a working temp directory and shell
    /// for the current platform:  (see ApplicationHelpers for any platform-specific methods)
    ///
    public YoutubeVideoDownloadRunner(final YoutubeArchiverConfiguration configuration)
    {
        super(YoutubeDownloaderRunType.VideoAudioDownload, configuration);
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

    @Override
    protected String GetCommandLineArguments(final Path executableTempDirectory)
    {
        // Command Template:  Replace {videoId}
        //
        return EXECUTE_VIDEO_DOWNLOAD_TEMPLATE.replace("{videoId}", this.request.videoId)
                                              .replace("{browser}", this.request.browserType.toString().toLowerCase());
    }

    @Override
    protected Path ProvideResult(Path executableTempDirectory, int exitCode)
    {
        if (exitCode != 0)
            return null;

        try
        {
            return VerifyAndMoveProduct(executableTempDirectory);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error moving or locating result audio file", e));
            return null;
        }
    }
}
