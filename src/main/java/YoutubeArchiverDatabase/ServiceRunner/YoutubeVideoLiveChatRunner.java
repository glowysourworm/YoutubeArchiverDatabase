package YoutubeArchiverDatabase.ServiceRunner;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChatMessage;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChatRawMessage;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class YoutubeVideoLiveChatRunner extends YoutubeDownloaderRunner<YoutubeLiveChat, YoutubeDownloaderRequest>
{
    private static final String EXECUTE_LIVE_CHAT_TEMPLATE = "--js-runtimes node --cookies-from-browser {browser} --remote-components ejs:github " +
                                                             "--write-subs --sub-langs live_chat --skip-download -o %(id)s {videoId}";

    private YoutubeDownloaderRequest request;

    /// Initializes the YoutubeCommentRunner with a working temp directory and shell
    /// for the current platform:  (see ApplicationHelpers for any platform-specific methods)
    ///
    /// @param configuration Application configuration
    ///
    public YoutubeVideoLiveChatRunner(YoutubeArchiverConfiguration configuration)
    {
        super(YoutubeDownloaderRunType.VideoLiveChat, configuration);
    }

    /// Initializes service
    ///
    /// @param initializationData Data specific to the initialization
    @Override
    public void Initialize(YoutubeDownloaderRequest initializationData)
    {
        this.request = initializationData;
    }

    /// Allows for re-initialization of the service with some new data
    ///
    /// @param initializationData Data specific to the initialization
    @Override
    public void ReInitialize(YoutubeDownloaderRequest initializationData)
    {
        this.request = initializationData;
    }

    /// Returns true if the service is initialized
    ///
    /// @return True if the service is initialized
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
    /// @return The result of the shell operation (or null by default)
    @Override
    protected YoutubeLiveChat ProvideResult(Path executableTempDirectory, int exitCode)
    {
        try
        {
            var liveChatFile = Path.of(executableTempDirectory.toString(), this.request.videoId + ".live_chat.json");

            // Live Chat file not created
            if (!Files.exists(liveChatFile))
                return null;

            var liveChatData = super.ParseDownloaderData_NDJSON(new TypeReference<YoutubeLiveChatRawMessage>(){}, executableTempDirectory, this.request.videoId + ".live_chat.json");

            if (liveChatData == null)
            {
                ApplicationHelpers.Log(LogMessage.Error("Error downloading live chat using yt-dlp"));
                return null;
            }

            var result = new ArrayList<YoutubeLiveChatMessage>();

            for (var chat :  liveChatData)
            {
                if (chat.getReplayChatItemAction() == null)
                    continue;

                if (chat.getReplayChatItemAction().getActions() == null)
                    continue;

                for (var action : chat.getReplayChatItemAction().getActions())
                {
                    var liveMessage = new YoutubeLiveChatMessage();

                    if (action.getAddChatItemAction() == null)
                        continue;

                    if (action.getAddChatItemAction().getItem() == null)
                        continue;

                    if (action.getAddChatItemAction().getItem().getLiveChatTextMessageRenderer() == null)
                        continue;

                    var body = action.getAddChatItemAction().getItem().getLiveChatTextMessageRenderer();

                    liveMessage.id = body.getId();
                    liveMessage.authorSimpleName = body.getAuthorName().getSimpleText();
                    liveMessage.authorChannelId = body.getAuthorExternalChannelId();
                    liveMessage.authorImageUrl = body.getAuthorPhoto().getThumbnails().getFirst().getUrl();
                    liveMessage.messageTimestamp = DateTimeHelpers.ParseTimestamp_Microseconds(body.getTimestampUsec());
                    liveMessage.videoTimestamp =  DateTimeHelpers.ParseTimestamp_Milliseconds(chat.getReplayChatItemAction().getVideoOffsetTimeMsec());
                    liveMessage.messageText = "";

                    // Emoji id's will be in the raw text. The glyphs will come from
                    // an external package.
                    //
                    if (body.getMessage() != null &&
                        body.getMessage().getRuns() != null)
                    {
                        for (var run : body.getMessage().getRuns())
                        {
                            if (run.getText() != null)
                                liveMessage.messageText += run.getText();
                        };
                    }

                    result.add(liveMessage);
                }
            }

            return new YoutubeLiveChat(this.request.videoId, result);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error parsing live chat", e));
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
        return EXECUTE_LIVE_CHAT_TEMPLATE.replace("{videoId}", this.request.videoId)
                                         .replace("{browser}", this.request.browserType.toString().toLowerCase());
    }
}
