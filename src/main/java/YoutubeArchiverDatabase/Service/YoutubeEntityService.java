package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class YoutubeEntityService implements IYoutubeArchiverInitializer
{
    /// Expected ID for yt-dlc root comment element (instead of "null")
    private final String YOUTUBE_DOWNLOADER_ROOT_ID = "root";

    private YoutubeArchiverConfiguration configuration;

    public YoutubeEntityService()
    {
    }

    public <T extends YoutubeArchiverEntityBase> T GetEntity(Class<T> entityType, String id)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntity(entityType, id);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e);
            return null;
        }
    }
    public <T extends YoutubeArchiverEntityBase> T GetEntityWhere(Class<T> entityType, SearchFilterModel query)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntityWhere(entityType, query);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return null;
        }
    }
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntities(Class<T> entityType)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntities(entityType);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }
    public <T extends YoutubeArchiverViewBase> EntityPagedResult<T> GetEntities(EntityPagedRequest<T> request)
    {
        return GetEntitiesImpl(request, request.searchModel);
    }
    public <T extends YoutubeArchiverEntityBase> Long GetEntityCount(Class<T> entityType)
    {
        return GetEntityCountWhere(entityType, SearchFilterModel.Default());
    }
    public <T extends YoutubeArchiverEntityBase> Long GetEntityCountWhere(Class<T> entityType, SearchFilterModel query)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntityCountWhere(entityType, query);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return 0L;
        }
    }

    public boolean ExecuteDeleteVideoStoredProcedure(String videoId)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.DeleteVideoStoredProcedure(videoId);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error executing database stored procedure:  " + e.getMessage(), e).Publish();
            return false;
        }
    }

    public boolean ExecuteDeleteChannelStoredProcedure(String channelId)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.DeleteChannelStoredProcedure(channelId);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error executing database stored procedure:  " + e.getMessage(), e).Publish();
            return false;
        }
    }

    /// Returns list of comments for video
    public EntityPagedResult<CommentView> GetVideoComments(EntityPagedRequest<CommentView> request, String videoId)
    {
        return GetEntitiesImpl(request, SearchFilterModel.FromEquals("videoId", videoId));
    }

    /// Returns live chat for video replay (orders chat messages by timestamp)
    /// @param videoId Id of video
    /// @return List of live chat messages
    public List<YoutubeChat> GetVideoLiveChat(String videoId)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetLiveChatForVideo(videoId);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }

    public <T extends YoutubeArchiverEntityBase> boolean AddUpdateEntitiesBulk(Class<T> entityType, List<T> entities)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // YoutubeChannel
            if (entityType.equals(YoutubeChannel.class))
                return connection.AddUpdateBulkChannels((List<YoutubeChannel>) entities);

            // YoutubeChannel (via ChannelView)
            if (entityType.equals(ChannelView.class))
                return connection.AddUpdateBulkChannelsFromViews((List<ChannelView>) entities);

            // YoutubeChat
            else if (entityType.equals(YoutubeChat.class))
                return connection.AddUpdateBulkChats((List<YoutubeChat>)entities);

            // YoutubeComment
            else if (entityType.equals(YoutubeComment.class))
                return connection.AddUpdateBulkComments((List<YoutubeComment>)entities);

            // YoutubeUser
            else if (entityType.equals(YoutubeUser.class))
                return connection.AddUpdateBulkUsers((List<YoutubeUser>)entities);

            // YoutubeVideo
            else if (entityType.equals(YoutubeVideo.class))
                return connection.AddUpdateBulkVideos((List<YoutubeVideo>) entities);

            // YoutubeVideo (via VideoView)
            else if (entityType.equals(VideoView.class))
                return connection.AddUpdateBulkVideosFromViews((List<VideoView>) entities);

            else
                throw new IllegalArgumentException("Unhandled database entity type: " + entityType.getSimpleName());
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating database entity:  " + e.getMessage(), e).Publish();
            return false;
        }
    }

    public <T extends YoutubeArchiverEntityBase> boolean AddUpdateEntity(T entity)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // YoutubeChannel
            if (entity.getClass().equals(YoutubeChannel.class))
                return connection.AddUpdate((YoutubeChannel) entity);

            // YoutubeChat
            else if (entity.getClass().equals(YoutubeChat.class))
                return connection.AddUpdate((YoutubeChat) entity);

            // YoutubeComment
            else if (entity.getClass().equals(YoutubeComment.class))
                return connection.AddUpdate((YoutubeComment) entity);

            // YoutubeUser
            else if (entity.getClass().equals(YoutubeUser.class))
                return connection.AddUpdate((YoutubeUser) entity);

            // YoutubeVideo
            else if (entity.getClass().equals(YoutubeVideo.class))
                return connection.AddUpdate((YoutubeVideo)entity);

            // ServiceRunnerVideo
            else if (entity.getClass().equals(ServiceRunnerVideo.class))
                return connection.AddUpdate((ServiceRunnerVideo)entity);

            // ServiceRunnerChannel
            else if (entity.getClass().equals(ServiceRunnerChannel.class))
                return connection.AddUpdate((ServiceRunnerChannel)entity);

            else
                throw new IllegalArgumentException("Unhandled database entity type: " + entity.getClass());
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating database entity:  " + e.getMessage(), e).Publish();
            return false;
        }
    }

    private <T extends YoutubeArchiverEntityBase> EntityPagedResult<T> GetEntitiesImpl(EntityPagedRequest<T> request, SearchFilterModel query)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntitiesPaged(request.entityType, query, request.pageNumber, request.pageSize);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new EntityPagedResult<>(new ArrayList<>(), 0, 0,0, 0, request.pageSize);
        }
    }

    /// Initializes the component with the application configuration: This will load necessary entity
    /// tables and make sure things are configured properly with respect to the database.
    ///
    /// @param configuration Application configuration
    public void Initialize(YoutubeArchiverConfiguration configuration)
    {
        this.configuration = configuration;

        // Procedure:  Initialize or verify all necessary entities; and that
        //             we have a proper configuration. Store the results here
        //             in case other components try to access the database.
        //
        // 1) Enum Tables (none)
        //
    }

    private void CheckInitialization()
    {
        if (!this.IsInitialized())
            throw new IllegalStateException("Must initialize YoutubeEntityService before using. There may have been a missed error during initialization. Please check the log.");
    }

    /// Returns true if the component has already been initialized
    ///
    /// @return true / false indicating initialization
    public boolean IsInitialized()
    {
        return this.configuration != null;
    }

    /// Applies yt-dlp metadata result to the proper database entities
    /// @param metadata Result entity from yt-dlp service
    /// @return True / False for success or failure
    public boolean ApplyMetadataResult(YoutubeVideoMetadata metadata)
    {
        CheckInitialization();

        var entityValidator = new YoutubeEntityValidator();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var youtubeChannel = connection.GetEntity(YoutubeChannel.class, metadata.channel_id);
            var youtubeVideo = connection.GetEntity(YoutubeVideo.class, metadata.id);
            var youtubeVideoExt = connection.GetEntity(YoutubeVideoExtension.class, metadata.id);

            // Bulk Insert
            var youtubeComments = new ArrayList<YoutubeComment>();

            // YoutubeChannel: Add (only)
            if (youtubeChannel == null)
            {
                youtubeChannel = YoutubeEntityMapper.Map(metadata);
                connection.AddUpdate(youtubeChannel);
            }

            // YoutubeVideo, YoutubeVideoExtension, YoutubeVideoOffline: Add / Update
            if (youtubeVideo == null)
            {
                youtubeVideo = new YoutubeVideo();

                youtubeVideo.id = metadata.id;
                youtubeVideo.channelId = youtubeChannel.id;
                youtubeVideo.title = metadata.title;
                youtubeVideo.owned = youtubeChannel.owned;
                youtubeVideo.subscribed = youtubeChannel.subscribed;
                youtubeVideo.dateCreated = Instant.now();
                youtubeVideo.dateModified = Instant.now();

                youtubeVideoExt = YoutubeEntityMapper.Map(youtubeVideo, metadata, "", "", "", false, false);

                // Default Values (for null extension tables)
                connection.AddUpdate(youtubeVideo, youtubeVideoExt, null);
            }

            // Comments:  TODO: Check this on the downloader side - create empty list
            if (metadata.comments == null)
                return true;

            // YoutubeComment(s):  Apply Bulk Insert
            for (var comment : metadata.comments)
            {
                // Procedure: Complete the related entities for each comment. The parent linked comments
                //            will be re-queried in a second loop.
                //
                // 1) User:  Add / Update
                // 2) Video: (already ready)
                // 3) Channel: (already ready)
                // 4) Comment (parent):  Query
                //

                var youtubeUser = connection.GetEntity(YoutubeUser.class, comment.author_id);
                var youtubeComment = connection.GetEntity(YoutubeComment.class, comment.id);

                // Add / Update
                if (youtubeUser == null)
                {
                    youtubeUser = new YoutubeUser();
                    youtubeUser.id =  comment.author_id;
                    youtubeUser.verified = comment.author_is_verified;
                    youtubeUser.name = comment.author;
                    youtubeUser.userIconURL = comment.author_thumbnail;
                }


                // -> Add / Update:  YoutubeUser (also validates and publishes validation messages)
                if (!connection.AddUpdate(youtubeUser))
                    continue;

                // NOTE:  Setting parent intentionally to null - set in the second loop.
                if (youtubeComment == null)
                {
                    youtubeUser = connection.GetEntity(YoutubeUser.class, comment.author_id);

                    if (youtubeUser == null)
                        ApplicationLog.Database().Error("Invalid YoutubeUser (from comment):  " + comment.id).Publish();

                    else
                    {
                        youtubeComment = new YoutubeComment();
                        youtubeComment.id = comment.id;
                        youtubeComment.userId = youtubeUser.id;
                        youtubeComment.videoId = youtubeVideo.id;
                        youtubeComment.channelId = youtubeChannel.id;
                        youtubeComment.dateCreated = Instant.ofEpochSecond(comment.timestamp);
                        youtubeComment.dateModified = Instant.ofEpochSecond(comment.timestamp);
                        youtubeComment.text = comment.text;

                        // Add to list
                        youtubeComments.add(youtubeComment);
                    }
                }

                // -> Add / Update:  YoutubeComment
                //connection.AddUpdateComment(youtubeComment);
            }

            ApplicationLog.Database()
                          .Info("Adding %1d YoutubeComment entities to the local database")
                          .FormatWith(youtubeComments.size())
                          .Publish();

            // YoutubeComment(s):  Bulk Insert (successful) -> link parent comments for the thread)
            //
            if (connection.AddUpdateBulkComments(youtubeComments))
            {
                // YoutubeComment:  Parent Comments
                for (var comment : metadata.comments)
                {
                    var youtubeComment = connection.GetEntity(YoutubeComment.class, comment.id);

                    if (youtubeComment == null)
                    {
                        ApplicationLog.Database().Error("Insert failed for YoutubeComment:  " + comment.id).Publish();
                    }

                    else if (youtubeComment.parentId == null &&
                             comment.parent != null &&
                            !comment.parent.isBlank() &&
                            !comment.parent.equals(YOUTUBE_DOWNLOADER_ROOT_ID))
                    {
                        var youtubeCommentParent = connection.GetEntity(YoutubeComment.class, comment.parent);

                        if (youtubeCommentParent == null)
                            ApplicationLog.Database().Error("Error inserting comments into database - missing parent comment: " + comment.parent).Publish();

                        // Update
                        else
                        {
                            youtubeComment.parentId = youtubeCommentParent.GetId();
                            connection.AddUpdate(youtubeComment);
                        }
                    }
                }
            }

            return true;
        }
        catch ( Exception e)
        {
            ApplicationLog.System().Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e).Publish();
            return false;
        }
    }

    /// Applies live chat messages from the yt-dlp service
    /// @param liveChat Live chat messages and related data
    /// @return success / failure
    public boolean ApplyLiveChatResult(YoutubeLiveChat liveChat)
    {
        CheckInitialization();

        var entityValidator = new YoutubeEntityValidator();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // Verify YoutubeVideo
            var youtubeVideo = connection.GetEntity(YoutubeVideo.class, liveChat.videoId);
            var youtubeLiveChats = new ArrayList<YoutubeChat>();

            if (youtubeVideo == null)
            {
                ApplicationLog.Database().Error("Cannot find YoutubeVideo:  " + liveChat.videoId).Publish();
                return false;
            }

            // Add / Update YoutubeChat(s)
            for (var chat : liveChat.liveChatMessages)
            {
                var youtubeChat = new YoutubeChat();

                youtubeChat.id = UUID.randomUUID().toString();
                youtubeChat.message = chat.messageText;
                youtubeChat.postedTimestamp = chat.messageTimestamp;
                youtubeChat.userChannelId =  chat.authorChannelId;
                youtubeChat.userImageUrl = chat.authorImageUrl;
                youtubeChat.userSimpleName = chat.authorSimpleName;
                youtubeChat.videoId = youtubeVideo.id;
                youtubeChat.videoTimestamp = chat.videoTimestamp;

                if (entityValidator.Validate(youtubeChat))
                    youtubeLiveChats.add(youtubeChat);
                else
                    ApplicationLog.Database().Error("Invalid Youtube Chat Message (cannot perform insert):  " + entityValidator.GetLastValidationMessage()).Publish();
            }

            ApplicationLog.Database().Info("Adding %1d YoutubeChat entities to the local database").FormatWith(youtubeLiveChats.size()).Publish();

            return connection.AddUpdateBulkChats(youtubeLiveChats);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e).Publish();
            return false;
        }
    }

    public boolean ApplyMediaDownloadResult(String videoId, Path mediaFile, boolean audioOnly)
    {
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var youtubeVideo = connection.GetEntity(YoutubeVideo.class, videoId);
            var youtubeVideoExt = connection.GetEntity(YoutubeVideoExtension.class, videoId);
            var youtubeOffline = connection.GetEntity(YoutubeVideoOffline.class, videoId);

            youtubeVideoExt.mediaFileName = mediaFile.toFile().toString();
            youtubeVideoExt.isDownloaded = true;
            youtubeVideoExt.isAudioOnlyDownload = audioOnly;

            return connection.AddUpdate(youtubeVideo, youtubeVideoExt, youtubeOffline);        // Handles Hash Value
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e).Publish();
            return false;
        }
    }
}
