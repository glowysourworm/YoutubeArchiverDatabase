package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerTypes;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class YoutubeEntityService implements IYoutubeArchiverInitializer
{
    /// Expected ID for yt-dlc root comment element (instead of "null")
    private final String YOUTUBE_DOWNLOADER_ROOT_ID = "root";

    private YoutubeArchiverConfiguration configuration;

    private boolean initializationResult;
    private String initializationMessage;

    public YoutubeEntityService()
    {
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
    public <T extends YoutubeArchiverEntityBase> EntityPagedResult<T> GetEntities(EntityPagedRequest<T> request)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // Serialize Search Filter
            var serializer = new SearchFilterSqlSerializer();

            // Create Where Clause:  If there is an error this will return null
            var whereClause = serializer.Serialize(request.searchModel);

            // Default (no where clause)
            if (whereClause == null || whereClause.isBlank())
                return connection.GetEntitiesPaged(request.entityType, request.pageNumber, request.pageSize);

            return connection.GetEntitiesPaged(request.entityType, whereClause, request.pageNumber, request.pageSize);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new EntityPagedResult<>(new ArrayList<>(), 0, 0,0, 0, request.pageSize);
        }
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


    public <T extends YoutubeArchiverEntityBase> int GetEntityCount(Class<T> entityType)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntityCount(entityType);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return 0;
        }
    }
    public <T extends YoutubeArchiverEntityBase> int GetEntityCountWhere(Class<T> entityType, String whereClause)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntityCountWhere(entityType, whereClause);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return 0;
        }
    }

    public List<VideoView> GetChannelVideos(String channelId)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetVideosForChannel(channelId);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }

    public List<ChannelView> GetMyChannels()
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntitiesWhere(ChannelView.class, "owned=true");
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }
    public List<ChannelView> GetSubscribedChannels()
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntitiesWhere(ChannelView.class, "subscribed=true");
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }
    public List<VideoView> GetMyVideos()
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntitiesWhere(VideoView.class, "owned=true");
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }
    public List<VideoView> GetSubscribedVideos()
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntitiesWhere(VideoView.class, "subscribed=true");
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }
    public List<UserView> GetMyUsers()
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // These are users, via comments, joined through the comment's channel, where
            // the channel itself is owned.
            return connection.GetEntitiesWhere(UserView.class, "owned=true");
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }

    public ChannelView GetChannelByName(String channelName)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // These are users, via comments, joined through the comment's channel, where
            // the channel itself is owned.
            return connection.GetEntityWhere(ChannelView.class, "title=" + channelName);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return null;
        }
    }

    public List<CommentView> GetVideoComments(String videoId)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetCommentsForVideo(videoId);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }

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

    /// Returns ServiceRunner for the target (OnlineEntity) provided. Defaults to null.
    /// @param targetId OnlineEntity id (PK) for the target of the service runner
    /// @return ServiceRunner instance or null
    public ServiceRunner GetServiceRunner(String targetId)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntityWhere(ServiceRunner.class, String.format("targetId='%1s'",targetId));
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return null;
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
        // 1) Enum Tables
        //

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var serviceRunnerTypes = connection.GetEntities(ServiceRunnerType.class);

            this.initializationMessage = "Loading and verifying ServiceRunnerType enum entities";
            this.initializationResult = false;

            // Match (local <-> database)
            for (var enumValue : ServiceRunnerTypes.values())
            {
                // Match by name
                var found = serviceRunnerTypes.stream()
                                              .filter(type -> type.name.equals(enumValue.getName()))
                                              .findFirst();

                // Add
                if (found.isEmpty())
                {
                    var entity = YoutubeEntityMapper.CreateNew(enumValue);
                    if (!connection.AddUpdate(entity))
                    {
                        this.initializationMessage = "Error adding entity " + entity.name + " to database";
                        return;
                    }

                }

                // Verify
                else
                {
                    ApplicationLog.Database()
                                  .Info("Verified (or created) entity %1s")
                                  .FormatWith(enumValue.getName())
                                  .Publish();
                }
            }

            this.initializationResult = true;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating database entity:  " + e.getMessage(), e).Publish();
            this.initializationResult = false;
        }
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
        return this.configuration != null && this.initializationResult;
    }

    /// Gets error / success message left from initialization. This would be the last step or error that
    /// occurred. You can also view the log; but this may be displayed to the user to file a bug report.
    /// @return Initialization message (last)
    public String GetInitializationMessage()
    {
        return this.initializationMessage;
    }

    public <T extends YoutubeArchiverEntityBase> boolean AddUpdateEntity(T entity)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // Table Hierarchy:  (Any Entity) <- TrackedEntity <- OnlineEntity <- YoutubeComment

            // YoutubeComment:  Requires historical comment creation
            if (entity.getClass().equals(YoutubeComment.class))
                return connection.AddUpdateComment((YoutubeComment) entity);

            // OnlineEntity
            else if (YoutubeEntityMapper.IsOnlineEntity(entity.getClass()))
                return connection.AddUpdateOnlineEntity(entity);

            // TrackedEntity
            else if (YoutubeEntityMapper.IsTrackedEntity(entity.getClass()))
                return connection.AddUpdateTrackedEntity(entity);

            // Any Entity (does not share TrackedEntity, or OnlineEntity tables)
            return connection.AddUpdate(entity);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating database entity:  " + e.getMessage(), e).Publish();
            return false;
        }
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
                connection.AddUpdateOnlineEntity(youtubeChannel);
            }

            // YoutubeVideo (hashed) <- YoutubeVideoExtension (non-hashed)

            // YoutubeVideo: Add / Update
            if (youtubeVideo == null)
            {
                youtubeVideo = YoutubeEntityMapper.Map(youtubeChannel, metadata);
                connection.AddUpdateOnlineEntity(youtubeVideo);
            }

            // YoutubeVideoExtension: Add / Update
            if (youtubeVideoExt == null)
            {
                youtubeVideoExt = YoutubeEntityMapper.Map(youtubeVideo, metadata, "", "", "", false, false);

                // Already logged
                if (youtubeVideoExt == null)
                    return false;

                connection.AddUpdate(youtubeVideoExt);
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
                    youtubeUser = YoutubeEntityMapper.MapToUser(comment);

                // -> Add / Update:  YoutubeUser
                if (entityValidator.Validate(youtubeUser))
                    connection.AddUpdateOnlineEntity(youtubeUser);
                else
                {
                    ApplicationLog.Database().Error("Invalid YoutubeUser (from comment):  " + entityValidator.GetLastValidationMessage()).Publish();
                    continue;
                }

                // NOTE:  Setting parent intentionally to null - set in the second loop.
                if (youtubeComment == null)
                {
                    // NOTE*** Was having trouble with inserting the entire YoutubeUser hierarchy!!!
                    //         Double check it here for now.
                    youtubeUser = connection.GetEntity(YoutubeUser.class, comment.author_id);

                    if (youtubeUser == null)
                        ApplicationLog.Database().Error("Invalid YoutubeUser (from comment):  " + comment.id).Publish();

                    else
                    {
                        youtubeComment = YoutubeEntityMapper.Map(comment, null, youtubeChannel.GetId(), youtubeVideo.GetId(), youtubeUser.GetId());

                        // Add to list
                        if (entityValidator.Validate(youtubeComment))
                            youtubeComments.add(youtubeComment);
                        else
                            ApplicationLog.Database().Error("Invalid YoutubeComment (from yt-dlp):  " + entityValidator.GetLastValidationMessage()).Publish();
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
            if (connection.AddUpdateCommentBulk(youtubeComments))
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
                            connection.AddUpdateComment(youtubeComment);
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

                youtubeChat.onlineEntityId = UUID.randomUUID().toString();
                youtubeChat.message = chat.messageText;
                youtubeChat.postedTimestamp = chat.messageTimestamp;
                youtubeChat.userChannelId =  chat.authorChannelId;
                youtubeChat.userImageUrl = chat.authorImageUrl;
                youtubeChat.userSimpleName = chat.authorSimpleName;
                youtubeChat.videoId = youtubeVideo.onlineEntityId;
                youtubeChat.videoTimestamp = chat.videoTimestamp;

                if (entityValidator.Validate(youtubeChat))
                    youtubeLiveChats.add(youtubeChat);
                else
                    ApplicationLog.Database().Error("Invalid Youtube Chat Message (cannot perform insert):  " + entityValidator.GetLastValidationMessage()).Publish();
            }

            ApplicationLog.Database().Info("Adding %1d YoutubeChat entities to the local database").FormatWith(youtubeLiveChats.size()).Publish();

            return connection.AddUpdateOnlineEntityBulk(youtubeLiveChats);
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

            youtubeVideoExt.mediaFileName = mediaFile.toFile().toString();
            youtubeVideoExt.isDownloaded = true;
            youtubeVideoExt.isAudioOnlyDownload = audioOnly;

            connection.AddUpdate(youtubeVideoExt);                  // Hash Value (update)
            connection.AddUpdateOnlineEntity(youtubeVideo);         // Updates Modified Date (based on hash value)

            return true;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e).Publish();
            return false;
        }
    }
}
