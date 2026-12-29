package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityGroupTypes;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntitiesWhere(Class<T> entityType, SearchFilterModel query)
    {
        return GetEntitiesImpl(entityType, query);
    }
    public <T extends YoutubeArchiverViewBase> EntityPagedResult<T> GetEntities(EntityPagedRequest<T> request)
    {
        return GetEntitiesImpl(request, request.searchModel);
    }
    public <T extends YoutubeArchiverEntityBase> Long GetEntityCount(Class<T> entityType)
    {
        return GetEntityCountWhere(entityType, SearchFilterModel.Default(entityType));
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
        return GetEntitiesImpl(request, SearchFilterModel.FromEquals(request.entityType, "videoId", videoId));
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
    private <T extends YoutubeArchiverEntityBase> List<T> GetEntitiesImpl(Class<T> entityType, SearchFilterModel query)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntitiesWhere(entityType, query);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e).Publish();
            return new ArrayList<>();
        }
    }

    /// Initializes the component with the application configuration: This will load necessary entity
    /// tables and make sure things are configured properly with respect to the database.
    ///
    /// @param configuration Application configuration
    public boolean Initialize(YoutubeArchiverConfiguration configuration)
    {
        this.configuration = configuration;

        // Procedure:  Initialize or verify all necessary entities; and that
        //             we have a proper configuration. Store the results here
        //             in case other components try to access the database.
        //
        // 1) Enum Tables [EntityGroupTypes]
        // 2) Entity Groups [EntityGroup] (for the basic entity tree)
        //


        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            for (var value : EntityGroupTypes.values())
            {
                // Existing Entity
                var entity = connection.GetEntityWhere(EntityGroupType.class, SearchFilterModel.FromEquals(EntityGroupType.class, "name", value.toString()));

                // Id (UUID), Name (entity string name)
                if (entity == null)
                {
                    entity = new EntityGroupType();
                    entity.name = value.toString();

                    connection.AddUpdate(entity);
                }

                // Entity Group (default)
                var entityGroup = connection.GetEntityWhere(EntityGroup.class, SearchFilterModel.FromEquals(EntityGroup.class, "typeId", entity.id));

                if (entityGroup == null)
                {
                    entityGroup = new EntityGroup();
                    entityGroup.name = value.toString();        // Entity Group Name (default)
                    entityGroup.typeId = entity.id;
                    entityGroup.parentId = null;
                    entityGroup.searchJson = "{}";

                    connection.AddUpdate(entityGroup);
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

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.ApplyMetadataResult(metadata);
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
            return connection.ApplyLiveChatResult(liveChat);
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
