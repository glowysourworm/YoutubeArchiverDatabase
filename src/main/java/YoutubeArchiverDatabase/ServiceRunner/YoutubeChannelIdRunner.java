package YoutubeArchiverDatabase.ServiceRunner;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class YoutubeChannelIdRunner extends YoutubeDownloaderRunner<String, YoutubeDownloaderRequest>
{
    private static final String EXECUTE_ID_TEMPLATE = "--js-runtimes node --cookies-from-browser {browser} --remote-components ejs:github " +
                                                      "yt-dlp --playlist-items 0 --print-to-file playlist:channel_id {fileName} {channelName}";

    // Name for the channel id file
    private static final String CHANNEL_FILE_NAME= "channelId.txt";

    // Youtube Url for the channel (The channel name also works for the downloader)
    private YoutubeDownloaderRequest request;

    public YoutubeChannelIdRunner(final YoutubeArchiverConfiguration configuration)
    {
        super(YoutubeDownloaderRunType.ChannelId, configuration);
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
    protected String ProvideResult(Path executableTempDirectory, int exitCode)
    {
        try
        {
            var fileName = Path.of(executableTempDirectory.toString(), CHANNEL_FILE_NAME);

            if (!Files.exists(fileName))
                throw new IllegalArgumentException("Youtube ChannelId Runner failed. No product file produced:  " + fileName.toString());

            var fileBuffer = new FileReader(fileName.toFile());

            // Read Video Metadata
            var fileContents = fileBuffer.readAllAsString();

            fileBuffer.close();

            // File should contain a single channel ID.
            return fileContents.trim();
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading channel id file", e).Publish();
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
        // Command Template:  Replace {videoFields}, {videoListFileName}, {channelUrl}
        //
        return EXECUTE_ID_TEMPLATE.replace("{channelName}", this.request.getChannelName())
                                  .replace("{fileName}", CHANNEL_FILE_NAME)
                                  .replace("{browser}", this.request.getBrowserType().toString().toLowerCase());
    }
}
