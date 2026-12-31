package YoutubeArchiverDatabase.service;


import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.YoutubeComment;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.Channel;
import com.google.api.services.youtube.model.Subscription;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class YoutubeGoogleService implements IYoutubeArchiverInitializer
{
    private final static String YOUTUBE_COMMENT_THREADS_API_OPTIONS = "snippet,replies";
    private final static String YOUTUBE_SUBSCRIPTIONS_API_OPTIONS = "snippet";
    private final static String YOUTUBE_CHANNEL_API_OPTIONS = "id,snippet,statistics,brandingSettings";

    // Readonly Scope (see Google API help)
    private final static String GOOGLE_API_SCOPE = "https://www.googleapis.com/auth/youtube.readonly";

    // This is part of the Jetty auth cache. The "user" is just a key for the
    // token store.
    private final static String CREDENTIALS_USER = "Youtube-Archiver-User";
    private final static String APPLICATION_NAME = "Youtube Archiver";

    private YoutubeArchiverConfiguration configuration;
    private YouTube service;
    private boolean initialized;

    public YoutubeGoogleService()
    {
    }

    /// Returns subscribed channels via your Google API's user account
    /// @return Minimum required channel data for entity instantiation
    public List<ChannelView> GetMyChannels()
    {
        CheckInitialization();

        var result = new ArrayList<ChannelView>();
        String pageToken = null;                        // Pass null to initialize paging

        try
        {
            do
            {
                // Google Youtube API V3
                var response = this.service
                                    .subscriptions()
                                    .list(List.of(YOUTUBE_SUBSCRIPTIONS_API_OPTIONS))
                                    .setMine(true)
                                    .setMaxResults(50L)
                                    .setPageToken(pageToken)
                                    .execute();

                // Map Response
                if (response.getItems() != null)
                {
                    // Subscription -> ChannelView
                    result.addAll(response.getItems().stream().map(this::MapChannel).toList());
                }

                pageToken = response.getNextPageToken();

            } while (pageToken != null);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error getting Youtube channels from Google API:  " + e.getMessage(), e).Publish();
        }

        return result;
    }

    /// Gets channel detail from the requested channels and returns the result
    /// @param channelIds Id's of channels to request
    /// @return List of completed channel data
    private List<ChannelView> GetChannels(List<String> channelIds)
    {
        CheckInitialization();

        var result = new ArrayList<ChannelView>();
        String pageToken = null;                        // Pass null to initialize paging

        try
        {
            do
            {
                // Google Youtube API V3
                var response = this.service
                                    .channels()
                                    .list(List.of(YOUTUBE_CHANNEL_API_OPTIONS))
                                    .setMaxResults(50L)
                                    .setPageToken(pageToken)
                                    .execute();

                // Map Response
                if (response.getItems() != null)
                {
                    // Subscription -> ChannelView
                    result.addAll(response.getItems().stream().map(this::MapChannel).toList());
                }

                pageToken = response.getNextPageToken();

            } while (pageToken != null);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error getting Youtube channels from Google API:  " + e.getMessage(), e).Publish();
        }

        return result;
    }

    private ChannelView MapChannel(Subscription subscription)
    {
        var channelId = subscription.getSnippet().getResourceId().getChannelId();
        var channelName = "(Unknown)";
        var channelTitle = subscription.getSnippet().getTitle();
        var channelDescription = subscription.getSnippet().getDescription();
        var channelThumbnailURL = subscription.getSnippet().getThumbnails().getDefault().getUrl();
        var channelPublishedDate = subscription.getSnippet().getPublishedAt();
        var channelSubscriberCount = 0;

        return new  ChannelView(channelId, channelTitle, channelName, channelDescription, channelThumbnailURL,"", false, false, true, channelPublishedDate, channelSubscriberCount);
    }

    private ChannelView MapChannel(Channel channel)
    {
        var channelId = channel.getId();
        var channelName = channel.getSnippet().getCustomUrl();
        var channelTitle = channel.getBrandingSettings().getChannel().getTitle();
        var channelDescription = channel.getBrandingSettings().getChannel().getDescription();
        var channelThumbnailURL = channel.getSnippet().getThumbnails().getDefault().getUrl();
        var channelBannerURL = channel.getBrandingSettings().getImage().getBannerImageUrl();
        var channelPublishedDate = channel.getSnippet().getPublishedAt();
        var channelSubscriberCount = channel.getStatistics().getSubscriberCount();

        var followerCount = 0;
        if (channelSubscriberCount != null)
            followerCount = channelSubscriberCount.intValue();

        return new  ChannelView(channelId, channelTitle, channelName, channelDescription, channelThumbnailURL, channelBannerURL, false, false, true,  channelPublishedDate, followerCount);
    }

    public List<YoutubeComment> GetCommentThreads(String videoId)
    {
        CheckInitialization();

        try
        {
            var response = service.commentThreads()
                    .list(Collections.singletonList(YOUTUBE_COMMENT_THREADS_API_OPTIONS))
                    .setKey(this.configuration.youtubeApiKey)
                    .setVideoId(videoId)
                    .execute();

            var result = new ArrayList<YoutubeComment>();

            for (var commentData : response.getItems())
            {
                var comment = new YoutubeComment();

                comment.id = commentData.getId();

                result.add(comment);
            }

            return result;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error getting Youtube comments from Google API:  " + e.getMessage(), e).Publish();
        }

        return new ArrayList<>();
    }

    public long GetQuota()
    {
        CheckInitialization();

        String projectId = "YOUR_PROJECT_ID";
        String service = "https://googleapis.com";

//        try (var client = com.google.api.cloudquotas.v1.CloudQuotasClient.create())
//        {
//            var parent = ServiceName.of(projectId, "global", service);
////
////            // Workaround for conflicting package class names
////            String parent = String.format(
////                    "projects/%s/locations/global/services/%s",
////                    projectId,
////                    "https://googleapis.com" // or e.g. "compute.googleapis.com"
////            );
//
//            for (var info : client.listQuotaInfos(parent).iterateAll())
//            {
//                ApplicationLog.System()
//                              .Info("Google Quota:  Id=%1s, Display=%2s, Metric=%3s")
//                              .FormatWith(info.getQuotaId(), info.getQuotaDisplayName(), info.getMetric())
//                              .Publish();
//
//                for (var dimensionInfo : info.getDimensionsInfosList())
//                {
//                    ApplicationLog.System()
//                                  .Info("Google Quota (dimension):  Value=%1d, Locations=%2s, Metric=%3s")
//                                  .FormatWith(dimensionInfo.getDetails().getValue(), dimensionInfo.getApplicableLocationsList())
//                                  .Publish();
//                }
//            }
//        }
//        catch (Exception e)
//        {
//            ApplicationLog.System().Error("Error querying Google Cloud Quota API:  " + e.getMessage(), e).Publish();
//        }

        return 0;
    }

    private void Authorize()
    {
        if (this.configuration.googleClientSecretsFile == null ||
            this.configuration.googleClientSecretsFile.isBlank())
            return;

        try(var reader = new FileReader(this.configuration.googleClientSecretsFile))
        {
            // This typically goes in the bin directory (probably using jetty); but I'm going
            // to avoid more configuration issues.
            var secrets = GoogleClientSecrets.load(GsonFactory.getDefaultInstance(), reader);

            // The Transport!!!
            var transport = GoogleNetHttpTransport.newTrustedTransport();

            // Authorization will break up the startup sequence if the secrets file is chosen. Otherwise, you'll be
            // instructed to restart.
            var authFlow = new GoogleAuthorizationCodeFlow.Builder(transport,
                                                                   GsonFactory.getDefaultInstance(),
                                                                   secrets,
                                                                   Collections.singleton(GOOGLE_API_SCOPE)).build();

            // Jetty credentials code flow
            var credentials = new AuthorizationCodeInstalledApp(authFlow, new LocalServerReceiver()).authorize(CREDENTIALS_USER);

            // Finally, this seemed the obvious solution.
            this.service = new YouTube.Builder(transport, GsonFactory.getDefaultInstance(), credentials)
                                      .setApplicationName(APPLICATION_NAME)
                                      .build();
            this.initialized = true;
        }
        catch (Error e)
        {
            ApplicationLog.System().Critical("Google Youtube API Error:  " + e.getMessage(), e).Publish();
            ApplicationLog.System().Critical("Google Youtube API Error:  Please contact application administrator.").Publish();

            this.service = null;
            this.initialized = false;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error initializing Google Youtube API:  " + e.getMessage(), e).Publish();
            ApplicationLog.System().Info("Google API:  1) Make sure you have registered a Google API account following the instructions in the help menu").Publish();
            ApplicationLog.System().Info("Google API:  2) Make sure your Youtube API key has been copied from your online account").Publish();
            ApplicationLog.System().Info("Google API:  3) Make sure your Client Secrets file has been copied into the install folder").Publish();
            ApplicationLog.System().Info("Google API:  4) Make sure you've updated the Youtube Archiver configuration to reflect these changes").Publish();

            this.service = null;
            this.initialized = false;
        }
    }

    /// Initializes the component with the application configuration
    ///
    /// @param configuration Application configuration
    @Override
    public boolean Initialize(YoutubeArchiverConfiguration configuration)
    {
        this.configuration = configuration;
        this.initialized = false;
        this.service = null;

        // this service initializes lazily due to browser interaction
        return true;
    }

    /// Returns true if the component has already been initialized
    ///
    /// @return true / false indicating initialization
    @Override
    public boolean IsInitialized()
    {
        return this.initialized;
    }

    /// Applies any code needed to dispose of the component
    @Override
    public void Dispose()
    {

    }

    private void CheckInitialization() throws IllegalStateException
    {
        if (!IsInitialized())
        {
            Authorize();
        }
        if (!IsInitialized())
            throw new IllegalStateException("Youtube Google API was not initialized. Please check that your API key is properly configured.");
    }
}
