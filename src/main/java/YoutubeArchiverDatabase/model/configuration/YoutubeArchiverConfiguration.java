package YoutubeArchiverDatabase.model.configuration;

import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class YoutubeArchiverConfiguration
{
    public String databaseHost;
    public int databasePort;
    public String databaseUser;
    public String databasePassword;
    public boolean enableTraceLogging;
    public String youtubeDataDirectory;
    public String youtubeApiKey;
    public String googleClientSecretsFile;

    /*
        Service Runner Configuration:  These will need defaults for when the user interacts to manually fetch data

        VideoMetadata:  Include Comments, Include Description, Include Live Chat, Include Formats, Include Subtitles
        VideoDownload:  Format Preference, Subtitle Preference, Audio Only
        VideoComments:
        VideoLiveChat:
        ChannelVideoList:  -> Perform Video Data Fetch(es) (except Video / Audio)

     */

    public ServiceRunnerChannel defaultChannelRunner;
    public ServiceRunnerVideo defaultVideoRunner;

    @JsonCreator
    public YoutubeArchiverConfiguration()
    {
        this.enableTraceLogging = false;
        this.databaseHost = "localhost";
        this.databasePort = 3306;
        this.databaseUser = "root";
        this.databasePassword = "";
        this.youtubeDataDirectory = "youtube-data";
        this.youtubeApiKey = "<YOUR GOOGLE API KEY>";

        this.defaultChannelRunner = new ServiceRunnerChannel();
        this.defaultVideoRunner = new ServiceRunnerVideo();
    }

    @JsonIgnore
    @Override
    public String toString()
    {
        return String.format("Host: %1s,\n Port: %2d,\nUser: %3s,\nPassword: %4s,\nYoutube-Api-Key: %5s,\nYoutube-Directory: %6s",
                this.databaseHost, this.databasePort, this.databaseUser, this.databasePassword, this.youtubeApiKey, this.youtubeDataDirectory);
    }
}