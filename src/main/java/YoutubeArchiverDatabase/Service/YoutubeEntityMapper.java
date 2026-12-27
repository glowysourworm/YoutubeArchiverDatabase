package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.time.LocalTime;
import java.util.UUID;

/// Maps types to <-> from YoutubeArchiverDatabase entities
public class YoutubeEntityMapper
{
    public static <T extends YoutubeArchiverEntityBase> T Map(T entity)
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        return (T)mapper.convertValue(entity, entity.getClass());
    }

    /// Creates a clone of the service runner. This is usually done for the defaults stored in the configuration
    /// @param serviceRunner Any other service runner
    /// @param channelId ID of the channel target (this is primarily here just as a reminder to set it)
    /// @return A local entity for storage
    public static ServiceRunnerChannel CreateNew(ServiceRunnerChannel serviceRunner, String channelId) throws IllegalArgumentException
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        var result = mapper.convertValue(serviceRunner, ServiceRunnerChannel.class);

        // Target Id
        result.id = UUID.randomUUID().toString();
        result.channelId = channelId;

        return result;
    }

    /// Creates a clone of the service runner. This is usually done for the defaults stored in the configuration
    /// @param serviceRunner Any other service runner
    /// @param videoId ID of the video target (this is primarily here just as a reminder to set it)
    /// @return A local entity for storage
    public static ServiceRunnerVideo CreateNew(ServiceRunnerVideo serviceRunner, String videoId) throws IllegalArgumentException
    {
        var mapper = ApplicationHelpers.CreateMapper(false);

        var result = mapper.convertValue(serviceRunner, ServiceRunnerVideo.class);

        // Target Id
        result.id = UUID.randomUUID().toString();
        result.videoId = videoId;

        return result;
    }

    /// Creates channel based on minimum requirements for putting it into the database
    /// @param metadata Metadata of the channel returned from a video download via yt-dlp
    /// @return A local entity for storage
    public static YoutubeChannel Map(YoutubeVideoMetadata metadata) throws IllegalArgumentException
    {
        // Sets Base Entity Defaults (valid) (will require PK)
        var result = new YoutubeChannel();

        // Nullable (other nullable fields are left out)
        result.followerCount = metadata.channel_follower_count;
        result.title = metadata.channel;
        result.verified = metadata.channel_is_verified;

        // Sets Base Entity Ids (required)
        result.id = metadata.channel_id;

        return result;
    }

    /// Maps a YoutubeVideo entity + yt-dlp downloader metadata into a new YoutubeVideoExtension entity. There
    /// should be one of these per YoutubeVideo.
    /// @param video YoutubeVideo entity (valid)
    /// @param metadata yt-dlp metadata result
    /// @param mediaFileName Name of file inside of the destination folder (with extension)
    /// @param descriptionFileName Name of the description file (.description) which has the extended video description
    /// @param formatsFileName Name of file (.formats) which has the format JSON data for the video (allowing users to chose format preferences)
    /// @param downloadIncluded Set to true if there was a download included for this entity
    /// @param downloadAudioOnly Set to true if the download was audio only
    /// @return YoutubeVideoExtension ready for insertion into the database
    public static YoutubeVideoExtension Map(YoutubeVideo video,
                                            YoutubeVideoMetadata metadata,
                                            String mediaFileName,
                                            String descriptionFileName,
                                            String formatsFileName,
                                            boolean downloadIncluded,
                                            boolean downloadAudioOnly)
    {
        try
        {
            // Sets Base Entity Defaults (valid) (will require PK using SetId)
            var result = new  YoutubeVideoExtension();

            // Sets Base Entity Ids (required)
            result.videoId = video.id;

            result.categories = String.join(", ", metadata.categories);
            result.commentCount = metadata.comment_count;
            result.descriptionFileName = descriptionFileName;
            result.duration = LocalTime.ofSecondOfDay(metadata.duration);  // Duration was in seconds
            result.formatExtension = metadata.ext;
            result.formatId = metadata.format_id;
            result.formatName = metadata.format;
            result.formatsFileName = formatsFileName;
            result.fullTitle = metadata.fulltitle;
            result.isAudioOnlyDownload = downloadAudioOnly;
            result.isDownloaded = downloadIncluded;
            result.isLive = metadata.is_live;
            result.likeCount = metadata.like_count;
            result.liveStatus = metadata.live_status;
            result.mediaFileName = mediaFileName;
            result.tags = String.join(", ", metadata.tags);
            result.viewCount = metadata.view_count;
            result.wasLive = metadata.was_live;

            return result;
        }
        catch ( Exception e)
        {
            ApplicationLog.System().Error("Error converting metadata timestamp to local time").Publish();
        }

        return null;
    }
}
