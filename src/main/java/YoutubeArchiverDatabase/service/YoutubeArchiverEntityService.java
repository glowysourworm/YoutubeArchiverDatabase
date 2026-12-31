package YoutubeArchiverDatabase.service;

import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.database.enumTable.EntityGroupTypes;
import YoutubeArchiverDatabase.database.model.*;
import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class YoutubeArchiverEntityService implements IYoutubeArchiverInitializer
{
    private YoutubeArchiverConfiguration configuration;

    public YoutubeArchiverEntityService()
    {
    }

    public <T extends YoutubeArchiverEntityBase> T GetEntity(Class<T> entityType, String id)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.Find(entityType, id).GetSinglePayload(entityType);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error reading entity data from database:  " + e.getMessage(), e);
            return null;
        }
    }
    public <T extends YoutubeArchiverEntityBase> T GetEntityWhere(Class<T> entityType, SearchFilterModel query)
    {
        return GetEntitiesImpl(query).GetSinglePayload(entityType);
    }
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntities(Class<T> entityType)
    {
        return GetEntitiesImpl(SearchFilterModel.Default(entityType)).GetPayload(entityType);
    }
    public <T extends YoutubeArchiverEntityBase> EntityResult GetEntitiesPaged(SearchFilterModel query)
    {
        return GetEntitiesImpl(query);
    }
    public <T extends YoutubeArchiverEntityBase> List<T> GetEntitiesWhere(Class<T> entityType, SearchFilterModel query)
    {
        return GetEntitiesImpl(query).GetPayload(entityType);
    }
    public <T extends YoutubeArchiverEntityBase> Long GetEntityCount(Class<T> entityType)
    {
        return GetEntityCountWhere(entityType, SearchFilterModel.Default(entityType));
    }
    public <T extends YoutubeArchiverEntityBase> Long GetEntityCountWhere(Class<T> entityType, SearchFilterModel query)
    {
        CheckInitialization();

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.Count(query).GetSinglePayload(Long.class);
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

//        // Database
//        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
//        {
//            return connection.DeleteVideoStoredProcedure(videoId);
//        }
//        catch (Exception e)
//        {
//            ApplicationLog.System().Error("Error executing database stored procedure:  " + e.getMessage(), e).Publish();
//            return false;
//        }

        return false;
    }

    public boolean ExecuteDeleteChannelStoredProcedure(String channelId)
    {
        CheckInitialization();

//        // Database
//        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
//        {
//            return connection.DeleteChannelStoredProcedure(channelId);
//        }
//        catch (Exception e)
//        {
//            ApplicationLog.System().Error("Error executing database stored procedure:  " + e.getMessage(), e).Publish();
//            return false;
//        }

        return false;
    }

    /// Returns list of comments for video
    public EntityResult GetVideoComments(int pageNumber, int pageSize, String videoId)
    {
        return GetEntitiesImpl(SearchFilterModel.FromEquals(CommentView.class, "videoId", videoId, pageNumber, pageSize, true));
    }

    /// Returns live chat for video replay (orders chat messages by timestamp)
    /// @param videoId Id of video
    /// @return List of live chat messages
    public EntityResult GetVideoLiveChat(String videoId)
    {
        // TODO: Add Order By to the SearchFilterModel
        //
        // "SELECT * FROM %1s WHERE videoId='%2s' ORDER BY videoTimestamp;"
        //
        var query = SearchFilterModel.FromEquals(LiveChatView.class, "videoId", videoId);

        return GetEntitiesImpl(query);
    }

    public <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateEntity(Class<T> entityType, T entity)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.AddUpdate(entityType, entity);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error persisting entity data to database:  " + e.getMessage(), e);
            return EntityResult.Error("Error persisting entity data to database:  " + e.getMessage());
        }
    }

    public <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateChannels(List<ChannelView> entities)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.AddUpdateChannels(entities);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error persisting entity data to database:  " + e.getMessage(), e);
            return EntityResult.Error("Error persisting entity data to database:  " + e.getMessage());
        }
    }

    /// Applies yt-dlp metadata result to the proper database entities
    /// @param metadata Result entity from yt-dlp service
    /// @return True / False for success or failure
    public EntityResult ApplyMetadataResult(YoutubeVideoMetadata metadata)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.ApplyYoutubeMetadata(metadata);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error persisting entity data to database:  " + e.getMessage(), e);
            return EntityResult.Error("Error persisting entity data to database:  " + e.getMessage());
        }
    }

    /// Applies live chat messages from the yt-dlp service
    /// @param liveChat Live chat messages and related data
    /// @return success / failure
    public EntityResult ApplyLiveChatResult(YoutubeLiveChat liveChat)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.ApplyLiveChat(liveChat);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error persisting entity data to database:  " + e.getMessage(), e);
            return EntityResult.Error("Error persisting entity data to database:  " + e.getMessage());
        }
    }

    public EntityResult ApplyMediaDownloadResult(String videoId, Path mediaFile, boolean audioOnly)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.ApplyMediaDownload(videoId, mediaFile, audioOnly);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error persisting entity data to database:  " + e.getMessage(), e);
            return EntityResult.Error("Error persisting entity data to database:  " + e.getMessage());
        }
    }

    private <T extends YoutubeArchiverEntityBase> EntityResult GetEntitiesImpl(SearchFilterModel query)
    {
        CheckInitialization();

        try(var connection = new YoutubeArchiverDatabaseConnection())
        {
            return connection.SelectMany(query);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error persisting entity data to database:  " + e.getMessage(), e);
            return EntityResult.Error("Error persisting entity data to database:  " + e.getMessage());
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

        var entityGroupTypes = new ArrayList<EntityGroupType>();
        var result = EntityResult.Default();

        try (var connection = new YoutubeArchiverDatabaseConnection())
        {
            // Entity Group Type (enum table)
            for (var value : EntityGroupTypes.values())
            {
                // Existing Entity
                var entityResult = connection.SelectOne(SearchFilterModel.FromEquals(EntityGroupType.class, "name", value.toString()));

                // Id (UUID), Name (entity string name)
                if (!entityResult.HasSingleResult(EntityGroupType.class))
                {
                    var entity = new EntityGroupType();
                    entity.name = value.toString();

                    result.Merge(connection.AddUpdate(EntityGroupType.class,entity));

                    entityGroupTypes.add(entity);
                }
                else
                {
                    entityGroupTypes.add(entityResult.GetSinglePayload(EntityGroupType.class));
                }
            }

            // Default Entity Groups
            for (var groupType : entityGroupTypes)
            {
                // Entity Group (default)
                var entityGroupResult = connection.SelectOne(SearchFilterModel.FromEquals(EntityGroup.class, "typeId", groupType.id));

                if (!entityGroupResult.HasSingleResult(EntityGroup.class))
                {
                    var entityGroup = new EntityGroup();
                    entityGroup.name = groupType.name;        // Entity Group Name (default)
                    entityGroup.typeId = groupType.id;
                    entityGroup.parentId = null;
                    entityGroup.searchJson = "{}";

                    result.Merge(connection.AddUpdate(EntityGroup.class, entityGroup));
                }
            }

            return true;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Database initialization error:  " + e.getMessage(), e);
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

    /// Applies any code needed to dispose of the component
    @Override
    public void Dispose()
    {

    }
}
