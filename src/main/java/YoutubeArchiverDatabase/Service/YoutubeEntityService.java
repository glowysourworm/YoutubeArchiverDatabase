package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;

import java.util.*;
import java.util.stream.Collectors;

public class YoutubeEntityService implements IYoutubeArchiverInitializer
{
    /// Expected ID for yt-dlc root comment element (instead of "null")
    private final String YOUTUBE_DOWNLOADER_ROOT_ID = "root";

    private Configuration configuration;

    private HashMap<String, LocalComment> localComments;
    private HashMap<String, UserGroup> userGroups;
    private HashMap<String, YoutubeChannel> youtubeChannels;
    private HashMap<String, YoutubeComment> youtubeComments;
    private HashMap<String, YoutubeCommentHistorical>  youtubeCommentHistoricals;
    private HashMap<String, YoutubeUser> youtubeUsers;
    private HashMap<String, YoutubeVideo> youtubeVideos;
    private HashMap<String, YoutubeVideoExtension>  youtubeVideoExtensions;

    public YoutubeEntityService()
    {
        this.localComments = new HashMap<>();
        this.userGroups = new HashMap<>();
        this.youtubeChannels = new HashMap<>();
        this.youtubeComments = new HashMap<>();
        this.youtubeCommentHistoricals = new HashMap<>();
        this.youtubeUsers = new HashMap<>();
        this.youtubeVideos = new HashMap<>();
        this.youtubeVideoExtensions = new HashMap<>();
    }

    public <T extends YoutubeArchiverEntityBase> List<T> GetEntities(Class<T> entityType)
    {
        if (!IsInitialized())
            throw new IllegalStateException("Must initialize YoutubeEntityService before using");

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var entities = connection.GetEntities(entityType);

            if (entityType == LocalComment.class)
            {
                this.localComments.clear();
                this.localComments.putAll(entities
                                  .stream()
                                  .map(LocalComment.class::cast)
                                  .collect(Collectors.toMap(item -> ((LocalComment)item).GetId(),
                                                            item -> item)));
            }
            else if (entityType == UserGroup.class)
            {
                this.userGroups.clear();
                this.userGroups.putAll(entities
                               .stream()
                               .map(UserGroup.class::cast)
                               .collect(Collectors.toMap(item -> ((UserGroup)item).GetId(),
                                                         item -> item)));
            }
            else if (entityType == YoutubeChannel.class)
            {
                this.youtubeChannels.clear();
                this.youtubeChannels.putAll(entities
                               .stream()
                               .map(YoutubeChannel.class::cast)
                               .collect(Collectors.toMap(item -> ((YoutubeChannel)item).GetId(),
                                                         item -> item)));
            }
            else if (entityType == YoutubeComment.class)
            {
                this.youtubeComments.clear();
                this.youtubeComments.putAll(entities
                               .stream()
                               .map(YoutubeComment.class::cast)
                               .collect(Collectors.toMap(item -> ((YoutubeComment)item).GetId(),
                                                         item -> item)));
            }
            else if (entityType == YoutubeCommentHistorical.class)
            {
                this.youtubeCommentHistoricals.clear();
                this.youtubeCommentHistoricals.putAll(entities
                               .stream()
                               .map(YoutubeCommentHistorical.class::cast)
                               .collect(Collectors.toMap(item -> ((YoutubeCommentHistorical)item).GetId(),
                                                         item -> item)));
            }
            else if (entityType == YoutubeUser.class)
            {
                this.youtubeUsers.clear();
                this.youtubeUsers.putAll(entities
                               .stream()
                               .map(YoutubeUser.class::cast)
                               .collect(Collectors.toMap(item -> ((YoutubeUser)item).GetId(),
                                                         item -> item)));
            }
            else if (entityType == YoutubeVideo.class)
            {
                this.youtubeVideos.clear();
                this.youtubeVideos.putAll(entities
                               .stream()
                               .map(YoutubeVideo.class::cast)
                               .collect(Collectors.toMap(item -> ((YoutubeVideo)item).GetId(),
                                                         item -> item)));
            }
            else if (entityType == YoutubeVideoExtension.class)
            {
                this.youtubeVideoExtensions.clear();
                this.youtubeVideoExtensions.putAll(entities
                               .stream()
                               .map(YoutubeVideoExtension.class::cast)
                               .collect(Collectors.toMap(item -> ((YoutubeVideoExtension)item).GetId(),
                                                         item -> item)));
            }

            return entities;
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            return new ArrayList<>();
        }
    }

    public <T extends YoutubeArchiverEntityBase> T GetEntity(Class<T> entityType, String id)
    {
        // Check Cached Entities (before going to the database)
        if (entityType == LocalComment.class && this.localComments.containsKey(id))
            return  (T)this.localComments.get(id);

        else if (entityType == UserGroup.class &&  this.userGroups.containsKey(id))
            return  (T)this.userGroups.get(id);

        else if (entityType == YoutubeChannel.class &&  this.youtubeChannels.containsKey(id))
            return   (T)this.youtubeChannels.get(id);

        else if (entityType == YoutubeComment.class && this.youtubeComments.containsKey(id))
            return   (T)this.youtubeComments.get(id);

        else if (entityType == YoutubeCommentHistorical.class &&  this.youtubeCommentHistoricals.containsKey(id))
            return  (T)this.youtubeCommentHistoricals.get(id);

        else if (entityType == YoutubeUser.class &&  this.youtubeUsers.containsKey(id))
            return   (T)this.youtubeUsers.get(id);

        else if (entityType == YoutubeVideo.class &&   this.youtubeVideos.containsKey(id))
            return   (T)this.youtubeVideos.get(id);

        else if (entityType == YoutubeVideoExtension.class && this.youtubeVideoExtensions.containsKey(id))
            return  (T)this.youtubeVideoExtensions.get(id);

        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntity(entityType, id);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            return null;
        }
    }

    public <T extends YoutubeArchiverEntityBase> int GetEntityCount(Class<T> entityType)
    {
        // Database
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetEntityCount(entityType);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            return 0;
        }
    }

    public List<VideoView> GetChannelVideos(String channelId)
    {
        // Cached Entities
//        if (this.youtubeChannels.containsKey(channelId))
//        {
//            return this.youtubeVideos
//                             .values()
//                             .stream()
//                             .filter(video -> video.getChannel().getId().equals(channelId))
//                             .collect(Collectors.toList());
//        }

        // Database (we'll figure out what to do to re-cache later) (TODO: Database Triggers / Re-Cache)
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetVideosForChannel(channelId);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            return new ArrayList<>();
        }
    }

    public List<CommentView> GetVideoComments(String videoId)
    {
        // Cached Entities
//        if (this.youtubeVideos.containsKey(videoId))
//        {
//            return this.youtubeComments
//                        .values()
//                        .stream()
//                        .filter(comment -> comment.getVideo().getId().equals(videoId))
//                        .collect(Collectors.toList());
//        }

        // Database (we'll figure out what to do to re-cache later) (TODO: Database Triggers / Re-Cache)
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetCommentsForVideo(videoId);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            return new ArrayList<>();
        }
    }

    public List<YoutubeChat> GetVideoLiveChat(String videoId)
    {
        // Cached Entities
//        if (this.youtubeVideos.containsKey(videoId))
//        {
//            return this.youtubeComments
//                        .values()
//                        .stream()
//                        .filter(comment -> comment.getVideo().getId().equals(videoId))
//                        .collect(Collectors.toList());
//        }

        // Database (we'll figure out what to do to re-cache later) (TODO: Database Triggers / Re-Cache)
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.GetLiveChatForVideo(videoId);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            return new ArrayList<>();
        }
    }

    /// Initializes the component with the application configuration
    ///
    /// @param configuration Application configuration
    public void Initialize(Configuration configuration)
    {
        this.configuration = configuration;
    }

    /// Returns true if the component has already been initialized
    ///
    /// @return true / false indicating initialization
    public boolean IsInitialized()
    {
        return this.configuration != null;
    }

    public <T extends YoutubeArchiverEntityBase> boolean UpdateEntity(T entity)
    {
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            return connection.AddUpdate(entity);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error updating database entity:  " + e.getMessage(), e));
            return false;
        }
    }

    /// Applies yt-dlp metadata result to the proper database entities
    /// @param metadata Result entity from yt-dlp service
    /// @return True / False for success or failure
    public boolean ApplyMetadataResult(YoutubeVideoMetadata metadata)
    {
        var entityValidator = new YoutubeEntityValidator();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var youtubeChannel = connection.GetEntity(YoutubeChannel.class, metadata.channelId);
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
                youtubeVideoExt = YoutubeEntityMapper.Map(youtubeVideo, metadata, "", false, false);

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

                var youtubeUser = connection.GetEntity(YoutubeUser.class, comment.authorId);
                var youtubeComment = connection.GetEntity(YoutubeComment.class, comment.id);

                // Add / Update
                if (youtubeUser == null)
                    youtubeUser = YoutubeEntityMapper.MapToUser(comment);

                // -> Add / Update:  YoutubeUser
                if (entityValidator.Validate(youtubeUser))
                    connection.AddUpdateOnlineEntity(youtubeUser);
                else
                {
                    ApplicationHelpers.Log(LogMessage.Error("Invalid YoutubeUser (from comment):  " + entityValidator.GetLastValidationMessage()));
                    continue;
                }

                // NOTE:  Setting parent intentionally to null - set in the second loop.
                if (youtubeComment == null)
                {
                    // NOTE*** Was having trouble with inserting the entire YoutubeUser hierarchy!!!
                    //         Double check it here for now.
                    youtubeUser = connection.GetEntity(YoutubeUser.class, comment.authorId);

                    if (youtubeUser == null)
                        ApplicationHelpers.Log(LogMessage.Error("Invalid YoutubeUser (from comment):  " + comment.id));

                    else
                    {
                        youtubeComment = YoutubeEntityMapper.Map(comment, null, youtubeChannel.GetId(), youtubeVideo.GetId(), youtubeUser.GetId());

                        // Add to list
                        if (entityValidator.Validate(youtubeComment))
                            youtubeComments.add(youtubeComment);
                        else
                            ApplicationHelpers.Log(LogMessage.Error("Invalid YoutubeComment (from yt-dlp):  " + entityValidator.GetLastValidationMessage()));
                    }
                }

                // -> Add / Update:  YoutubeComment
                //connection.AddUpdateComment(youtubeComment);
            }

            ApplicationHelpers.Log(LogMessage.Info("Adding %1d YoutubeComment entities to the local database", youtubeComments.size()));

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
                        ApplicationHelpers.Log(LogMessage.Error("Insert failed for YoutubeComment:  " + comment.id));
                    }

                    else if (youtubeComment.getParentId() == null &&
                             comment.parent != null &&
                            !comment.parent.isBlank() &&
                            !comment.parent.equals(YOUTUBE_DOWNLOADER_ROOT_ID))
                    {
                        var youtubeCommentParent = connection.GetEntity(YoutubeComment.class, comment.parent);

                        if (youtubeCommentParent == null)
                            ApplicationHelpers.Log(LogMessage.Error("Error inserting comments into database - missing parent comment: " + comment.parent));

                        // Update
                        else
                        {
                            youtubeComment.setParentId(youtubeCommentParent.GetId());
                            connection.AddUpdateComment(youtubeComment);
                        }
                    }
                }
            }

            return true;
        }
        catch ( Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e));
            return false;
        }
    }

    /// Applies live chat messages from the yt-dlp service
    /// @param liveChat Live chat messages and related data
    /// @return success / failure
    public boolean ApplyLiveChatResult(YoutubeLiveChat liveChat)
    {
        var entityValidator = new YoutubeEntityValidator();

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            // Verify YoutubeVideo
            var youtubeVideo = connection.GetEntity(YoutubeVideo.class, liveChat.videoId);
            var youtubeLiveChats = new ArrayList<YoutubeChat>();

            if (youtubeVideo == null)
            {
                ApplicationHelpers.Log(LogMessage.Error("Cannot find YoutubeVideo:  " + liveChat.videoId));
                return false;
            }

            // Add / Update YoutubeChat(s)
            for (var chat : liveChat.liveChatMessages)
            {
                var youtubeChat = new YoutubeChat();

                youtubeChat.setOnlineEntityId(UUID.randomUUID().toString());
                youtubeChat.setMessage(chat.messageText);
                youtubeChat.setPostedTimestamp(chat.messageTimestamp);
                youtubeChat.setUserChannelId(chat.authorChannelId);
                youtubeChat.setUserImageUrl(chat.authorImageUrl);
                youtubeChat.setUserSimpleName(chat.authorSimpleName);
                youtubeChat.setVideoId(youtubeVideo.GetId());
                youtubeChat.setVideoTimestamp(chat.videoTimestamp);

                if (entityValidator.Validate(youtubeChat))
                    youtubeLiveChats.add(youtubeChat);
                else
                    ApplicationHelpers.Log(LogMessage.Error("Invalid Youtube Chat Message (cannot perform insert):  " + entityValidator.GetLastValidationMessage()));
            }

            ApplicationHelpers.Log(LogMessage.Info("Adding %1d YoutubeChat entities to the local database", youtubeLiveChats.size()));

            return connection.AddUpdateOnlineEntityBulk(youtubeLiveChats);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e));
            return false;
        }
    }
}
