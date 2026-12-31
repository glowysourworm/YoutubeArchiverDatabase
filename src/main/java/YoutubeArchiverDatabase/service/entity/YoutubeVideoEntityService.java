package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.database.model.YoutubeVideo;
import YoutubeArchiverDatabase.database.model.YoutubeVideoExtension;
import YoutubeArchiverDatabase.database.model.YoutubeVideoOffline;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.YoutubeEntityHashCalculator;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

public class YoutubeVideoEntityService extends AnyEntityService
{
    public YoutubeVideoEntityService(Session session)
    {
        super(session);
    }

    public EntityResult AddUpdate(YoutubeVideo video)
    {
        // AddUpdate (YoutubeVideo, YoutubeVideoExtension YoutubeVideoOffline)
        return AddUpdateImpl(video,null,null);
    }

    public EntityResult AddUpdate(YoutubeVideo video, YoutubeVideoExtension videoExt)
    {
        // AddUpdate (YoutubeVideo, YoutubeVideoExtension YoutubeVideoOffline)
        return AddUpdateImpl(video,videoExt,null);
    }

    public EntityResult AddUpdateBulkVideosFromViews(List<VideoView> videos)
    {
        var entityResult = EntityResult.Default();

        for (VideoView videoView : videos)
        {
            // First, look up the video from the view
            var video = Find(YoutubeVideo.class, videoView.id);
            var videoOffline = new YoutubeVideoOffline();
            var videoExtension = new YoutubeVideoExtension();

            if (video == null)
                video = new YoutubeVideo();

            video.id =  videoView.id;
            video.title = videoView.title;
            video.owned = videoView.owned;
            video.imageURL = videoView.imageURL;
            video.subscribed = videoView.subscribed;
            video.dateModified = videoView.dateModified;
            video.dateCreated = videoView.dateCreated;
            video.dateDeleted = videoView.dateDeleted;
            video.dateDeletedOnline = videoView.dateDeletedOnline;

            videoOffline.videoId = videoView.id;
            videoOffline.note = videoView.note;
            videoOffline.unread = videoView.unread;
            videoOffline.important = videoView.important;
            videoOffline.suspicious = videoView.suspicious;
            videoOffline.malicious = videoView.malicious;

            videoExtension.videoId = videoView.id;
            videoExtension.categories = videoView.categories;
            videoExtension.commentCount = videoView.commentCount;
            videoExtension.descriptionFileName = videoView.descriptionFileName;
            videoExtension.duration = videoView.duration;
            videoExtension.formatExtension = videoView.formatExtension;
            videoExtension.formatId = videoView.formatId;
            videoExtension.formatName = videoView.formatName;
            videoExtension.formatsFileName = videoView.formatsFileName;
            videoExtension.fullTitle = videoView.fullTitle;
            videoExtension.isAudioOnlyDownload = videoView.isAudioOnlyDownload;
            videoExtension.isDownloaded = videoView.isDownloaded;
            videoExtension.isLive = videoView.isLive;
            videoExtension.likeCount = videoView.likeCount;
            videoExtension.liveStatus = videoView.liveStatus;
            videoExtension.mediaFileName = videoView.mediaFileName;
            videoExtension.subtitlesFileName = videoView.subtitlesFileName;
            videoExtension.tags = videoView.tags;
            videoExtension.viewCount = videoView.viewCount;
            videoExtension.wasLive = videoView.wasLive;

            video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

            entityResult.Merge(AddUpdateImpl(video, videoExtension, videoOffline));
        }

        return entityResult;
    }

    public EntityResult ApplyMediaDownloadResult(String videoId, Path mediaFile, boolean audioOnly)
    {
        var youtubeVideo = Find(YoutubeVideo.class, videoId);
        var youtubeVideoExt = Find(YoutubeVideoExtension.class, videoId);
        var youtubeOffline = Find(YoutubeVideoOffline.class, videoId);

        if (youtubeVideo == null ||  youtubeVideoExt == null || youtubeOffline == null)
            return EntityResult.Error("Cannot apply media download result:  Missing base entities (related to the video)");

        youtubeVideoExt.mediaFileName = mediaFile.toFile().toString();
        youtubeVideoExt.isDownloaded = true;
        youtubeVideoExt.isAudioOnlyDownload = audioOnly;

        return AddUpdateImpl(youtubeVideo,youtubeVideoExt,youtubeOffline);
    }

    private EntityResult AddUpdateImpl(YoutubeVideo videoData,
                                        YoutubeVideoExtension videoExtensionData,
                                        YoutubeVideoOffline videoOfflineData)
    {
        if (videoData == null)
            throw new IllegalArgumentException("Invalid YoutubeVideo data - must have a valid entity for database insertion");

        // Procedure:
        //
        // 1) Check for existing data
        // 2) If existing data, map new data checking hash values
        //      -> Hash Value (new):   Create / Store Historical Comment
        //      -> Hash Value (equal): Complete session (nothing to do)
        // 3) Else
        //      -> Fix Improper Storage:  Missing (FK) entities
        //      -> Repeat #2 (no historical comment)
        //

        // Lookup Existing Data
        var video = Find(YoutubeVideo.class, videoData.id);

        var videoExtension = videoExtensionData != null ? Find(YoutubeVideoExtension.class, videoExtensionData.videoId) :
                             Search(YoutubeVideoExtension.class, SearchFilterModel.FromEquals(YoutubeVideoExtension.class, "videoId", videoData.id));

        var videoOffline = videoOfflineData != null ? Find(YoutubeVideoOffline.class, videoOfflineData.videoId) :
                           Search(YoutubeVideoOffline.class, SearchFilterModel.FromEquals(YoutubeVideoOffline.class, "videoId", videoData.id));

        // Add
        if (video == null)
        {
            if (videoExtension == null)
            {
                videoExtension = videoExtensionData != null ? YoutubeEntityMapper.Map(videoExtensionData) : new YoutubeVideoExtension();
                videoExtension.videoId = videoData.id;
            }

            if (videoOffline == null)
            {
                videoOffline = videoOfflineData != null ? YoutubeEntityMapper.Map(videoOfflineData) : new YoutubeVideoOffline();

                // Youtube Video Offline:  Unread
                videoOffline.unread = true;
                videoOffline.videoId = videoData.id;
            }

            // Youtube Video (map from data)
            video = YoutubeEntityMapper.Map(videoData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

            // Validate -> Add
            return Persist(video, videoOffline, videoExtension);
        }

        // Update: Improper Storage
        else if (videoExtension == null || videoOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Database entity/entities missing for YoutubeVideo. Creating default(s):  " + videoData.id)
                          .Publish();

            // Map Values: Scalars for the YoutubeVideo
            video = YoutubeEntityMapper.Map(videoData);

            // Youtube Video Extension: Map / Create
            videoExtension = videoExtensionData != null ? YoutubeEntityMapper.Map(videoExtensionData) : new YoutubeVideoExtension(videoData.id);

            // Youtube Video Offline: Map / Create
            videoOffline = videoOfflineData != null ? YoutubeEntityMapper.Map(videoOfflineData) : new YoutubeVideoOffline(videoData.id);

            // Youtube Video:  Modified
            video.dateModified = Instant.now();

            // Youtube Video Offline:  Unread
            videoOffline.unread = true;

            // Hash Value
            video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

            // Validate -> Add -> Update (also, in order seen here)
            return Persist(videoExtension, videoOffline, video);
        }

        // Update: Proper Storage
        else
        {
            var oldHashValue = video.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(videoData, videoExtensionData, videoOfflineData);

            // Tracked Entity:  Update the hash value
            if (!oldHashValue.equals(newHashValue))
            {
                // Map Values: Update Existing
                video = YoutubeEntityMapper.Map(videoData);
                videoExtension = YoutubeEntityMapper.Map(videoExtensionData);
                videoOffline = YoutubeEntityMapper.Map(videoOfflineData);

                // Update Tracking
                video.dateModified = Instant.now();

                // Mark Unread
                videoOffline.unread = true;

                // Update Hash Value
                video.hashValue = YoutubeEntityHashCalculator.CreateHashValue(video, videoExtension, videoOffline);

                // Validate -> Update
                return Persist(videoExtension, videoOffline, video);
            }
            else
                return EntityResult.Default();
        }
    }
}
