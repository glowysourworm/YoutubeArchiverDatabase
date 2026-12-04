package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;

import java.util.ArrayList;
import java.util.List;

public class YoutubeEntityService implements IYoutubeArchiverInitializer
{
    private Configuration configuration;

    private List<LocalComment> localComments;
    private List<UserGroup> userGroups;
    private List<YoutubeChannel> youtubeChannels;
    private List<YoutubeComment> youtubeComments;
    private List<YoutubeCommentHistorical>  youtubeCommentHistoricals;
    private List<YoutubeUser> youtubeUsers;
    private List<YoutubeVideo> youtubeVideos;
    private List<YoutubeVideoExtension>  youtubeVideoExtensions;

    public YoutubeEntityService()
    {
        this.localComments = new ArrayList<>();
        this.userGroups = new ArrayList<>();
        this.youtubeChannels = new ArrayList<>();
        this.youtubeComments = new ArrayList<>();
        this.youtubeCommentHistoricals = new ArrayList<>();
        this.youtubeUsers = new ArrayList<>();
        this.youtubeVideos = new ArrayList<>();
        this.youtubeVideoExtensions = new ArrayList<>();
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
                this.localComments.addAll(entities.stream().map(LocalComment.class::cast).toList());
            }
            else if (entityType == UserGroup.class)
            {
                this.userGroups.clear();
                this.userGroups.addAll(entities.stream().map(UserGroup.class::cast).toList());
            }
            else if (entityType == YoutubeChannel.class)
            {
                this.youtubeChannels.clear();
                this.youtubeChannels.addAll(entities.stream().map(YoutubeChannel.class::cast).toList());
            }
            else if (entityType == YoutubeComment.class)
            {
                this.youtubeComments.clear();
                this.youtubeComments.addAll(entities.stream().map(YoutubeComment.class::cast).toList());
            }
            else if (entityType == YoutubeCommentHistorical.class)
            {
                this.youtubeCommentHistoricals.clear();
                this.youtubeCommentHistoricals.addAll(entities.stream().map(YoutubeCommentHistorical.class::cast).toList());
            }
            else if (entityType == YoutubeUser.class)
            {
                this.youtubeUsers.clear();
                this.youtubeUsers.addAll(entities.stream().map(YoutubeUser.class::cast).toList());
            }
            else if (entityType == YoutubeVideo.class)
            {
                this.youtubeVideos.clear();
                this.youtubeVideos.addAll(entities.stream().map(YoutubeVideo.class::cast).toList());
            }
            else if (entityType == YoutubeVideoExtension.class)
            {
                this.youtubeVideoExtensions.clear();
                this.youtubeVideoExtensions.addAll(entities.stream().map(YoutubeVideoExtension.class::cast).toList());
            }

            return entities;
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
}
