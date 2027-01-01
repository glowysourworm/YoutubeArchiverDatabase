package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.*;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.Comment;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.time.Instant;
import java.util.List;

public class YoutubeMetadataEntityService extends AnyEntityService
{
    private static final String YOUTUBE_DOWNLOADER_ROOT_ID = "root";

    private final YoutubeChannelEntityService youtubeChannelEntityService;
    private final YoutubeVideoEntityService youtubeVideoEntityService;
    private final YoutubeCommentEntityService youtubeCommentEntityService;
    private final YoutubeUserEntityService youtubeUserEntityService;

    public YoutubeMetadataEntityService(Session session)
    {
        super(session);

        this.youtubeChannelEntityService = new YoutubeChannelEntityService(session);
        this.youtubeVideoEntityService = new YoutubeVideoEntityService(session);
        this.youtubeCommentEntityService = new YoutubeCommentEntityService(session);
        this.youtubeUserEntityService = new YoutubeUserEntityService(session);
    }

    public EntityResult ApplyMetadata(YoutubeVideoMetadata metadata)
    {
        // Procedure:  The bulk of the inserts are comments. So, the transactions
        //             will be broken up around blocks of comments. The users and
        //             other data will be in separate transactions
        //
        // 1) YoutubeChannel, YoutubeVideo (owner data is just the simple name, no ID)
        // 2) YoutubeComment (bulk transaction(s))
        // 3) YoutubeComment (parent comment FK's) (bulk transaction(s))
        //

        // YoutubeChannel, YoutubeVideo
        EntityResult channelResult = AddUpdateChannel(metadata);
        EntityResult commentsResult = null;
        EntityResult commentParentsResult = null;

        // YoutubeChannel, YoutubeVideo (should now be populated)
        var youtubeChannel = Find(YoutubeChannel.class, metadata.channel_id);
        var youtubeVideo = Find(YoutubeVideo.class, metadata.id);
        var comments = metadata.comments;

        if (youtubeChannel != null && youtubeVideo != null && comments != null && !comments.isEmpty())
        {
            commentsResult = AddUpdateComments(youtubeChannel, youtubeVideo, comments);
            commentParentsResult = AddUpdateCommentParents(comments);

            channelResult.Merge(commentsResult);
            channelResult.Merge(commentParentsResult);
        }

        return channelResult;
    }

    private EntityResult AddUpdateChannel(YoutubeVideoMetadata metadata)
    {
        var sessionResult = EntityResult.Default();

        // Existing Data
        var youtubeChannel = Find(YoutubeChannel.class, metadata.channel_id);
        var youtubeVideo = Find(YoutubeVideo.class, metadata.id);
        var youtubeVideoExt = Find(YoutubeVideoExtension.class, metadata.id);

        // YoutubeChannel: Add (only)
        if (youtubeChannel == null)
        {
            youtubeChannel = YoutubeEntityMapper.Map(metadata);

            sessionResult.Merge(this.youtubeChannelEntityService.AddUpdate(youtubeChannel));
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

            youtubeVideoExt = YoutubeEntityMapper.Map(youtubeVideo, metadata, "", "", "", false,
                                                      false);

            // Default Values (for null extension tables)
            sessionResult.Merge(this.youtubeVideoEntityService.AddUpdate(youtubeVideo, youtubeVideoExt));
        }

        return sessionResult;
    }

    private EntityResult AddUpdateComments(YoutubeChannel youtubeChannel, YoutubeVideo youtubeVideo, List<Comment> comments)
    {
        var entityResult = EntityResult.Default();

        // YoutubeComment(s):  Apply Bulk Insert
        for (var comment : comments)
        {
            // Procedure: Complete the related entities for each comment. The parent linked comments
            //            will be re-queried in a second loop.
            //
            // 1) User:  Add / Update
            // 2) Video: (already ready)
            // 3) Channel: (already ready)
            // 4) Comment (parent):  Query
            //

            var youtubeUser = Find(YoutubeUser.class, comment.author_id);
            var youtubeComment = Find(YoutubeComment.class, comment.id);

            // Add / Update
            if (youtubeUser == null)
            {
                youtubeUser = new YoutubeUser();
                youtubeUser.id = comment.author_id;
                youtubeUser.verified = comment.author_is_verified;
                youtubeUser.name = comment.author;
                youtubeUser.userIconURL = comment.author_thumbnail;
            }
            else
            {
                youtubeUser.verified = comment.author_is_verified;
                youtubeUser.name = comment.author;
                youtubeUser.userIconURL = comment.author_thumbnail;
            }

            // YoutubeUser
            entityResult.Merge(this.youtubeUserEntityService.AddUpdate(youtubeUser));

            // NOTE:  Setting parent intentionally to null - set in the second loop.
            if (youtubeComment == null)
            {
                youtubeUser = Find(YoutubeUser.class, comment.author_id);

                if (youtubeUser == null)
                    ApplicationLog.Database()
                                  .Error("Invalid YoutubeUser (from comment):  " + comment.id)
                                  .Publish();

                else
                {
                    // Parent ID Set Below
                    youtubeComment = new YoutubeComment();
                    youtubeComment.id = comment.id;
                    youtubeComment.userId = youtubeUser.id;
                    youtubeComment.videoId = youtubeVideo.id;
                    youtubeComment.channelId = youtubeChannel.id;
                    youtubeComment.dateCreated = Instant.ofEpochSecond(comment.timestamp);
                    youtubeComment.dateModified = Instant.ofEpochSecond(comment.timestamp);
                    youtubeComment.text = comment.text;

                    // YoutubeComment
                    entityResult.Merge(this.youtubeCommentEntityService.AddUpdate(youtubeComment));
                }
            }
        }

        return entityResult;
    }

    private EntityResult AddUpdateCommentParents(List<Comment> comments)
    {
        var sessionResult = EntityResult.Default();

        // YoutubeComment:  Parent Comments
        for (var comment : comments)
        {
            var youtubeComment = Find(YoutubeComment.class, comment.id);

            if (youtubeComment == null)
            {
                ApplicationLog.Database()
                              .Trace("Insert failed for YoutubeComment:  " + comment.id)
                              .Publish();

                return EntityResult.Error("Insert failed for YoutubeComment:  " + comment.id);
            }

            else if (youtubeComment.parentId == null &&
                     comment.parent != null &&
                    !comment.parent.isBlank() &&
                    !comment.parent.equals(YOUTUBE_DOWNLOADER_ROOT_ID))
            {
                var youtubeCommentParent = Find(YoutubeComment.class, comment.parent);

                if (youtubeCommentParent == null)
                {
                    ApplicationLog.Database()
                                  .Trace("Error inserting comments into database - missing parent comment: " + comment.parent)
                                  .Publish();

                    return EntityResult.Error("Error inserting comments into database - missing parent comment: " + comment.parent);
                }

                // Update
                else
                {
                    // YoutubeComment: Parent Id
                    youtubeComment.parentId = youtubeCommentParent.id;

                    sessionResult.Merge(this.youtubeCommentEntityService.AddUpdate(youtubeComment));
                }
            }
        }

        return sessionResult;
    }
}
