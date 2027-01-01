package YoutubeArchiverDatabase.service.entity;

import YoutubeArchiverDatabase.database.model.YoutubeComment;
import YoutubeArchiverDatabase.database.model.YoutubeCommentHistorical;
import YoutubeArchiverDatabase.database.model.YoutubeCommentOffline;
import YoutubeArchiverDatabase.service.YoutubeEntityHashCalculator;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.model.EntityResult;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.Session;

import java.time.Instant;

public class YoutubeCommentEntityService extends AnyEntityService
{
    public YoutubeCommentEntityService(Session session)
    {
        super(session);
    }

    public EntityResult AddUpdate(YoutubeComment comment)
    {
        // Procedure:  Create new offline entity if none exists. Add / Update
        //             will take care of persisting non-null data.
        //
        var offlineData = Find(YoutubeCommentOffline.class, comment.id);

        if (offlineData == null)
        {
            offlineData = new YoutubeCommentOffline();
            offlineData.commentId = comment.id;
            offlineData.unread = true;
        }

        return AddUpdateImpl(comment, offlineData, false);
    }
    public EntityResult AddUpdateImpl(YoutubeComment commentData, YoutubeCommentOffline commentOfflineData, boolean persistHistoricalComment)
    {
        if (commentData == null || commentOfflineData == null)
            throw new IllegalArgumentException("Invalid YoutubeComment data - must have a valid entity for database insertion");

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

        // Database Check: YoutubeComment, YoutubeCommentOffline
        var comment = Find(YoutubeComment.class, commentData.id);
        var commentOffline = Find(YoutubeCommentOffline.class, commentOfflineData.commentId);

        // Add
        if (comment == null)
        {
            if (commentOffline == null)
            {
                commentOffline = YoutubeEntityMapper.Map(commentOfflineData);

                // Youtube Video Offline:  Unread
                commentOffline.unread = true;
                commentOffline.commentId = commentData.id;
            }

            comment = YoutubeEntityMapper.Map(commentData);

            // Hash Value:  This carries the relevant information about what values we're tracking
            //              for "what constitutes modification" of the entity
            comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(comment, commentOffline);

            // Validate -> Add
            return Persist(comment, commentOffline);
        }

        // Update:  Improper Storage
        else if (commentOffline == null)
        {
            ApplicationLog.Database()
                          .Warning("Offline entity missing for comment. Creating default:  " + commentData.GetId())
                          .Publish();

            // Map Values: Scalars for the YoutubeComment
            comment = YoutubeEntityMapper.Map(commentData);

            // Youtube Comment Offline: Map / Create
            commentOffline = YoutubeEntityMapper.Map(commentOfflineData);

            // Youtube Comment:  Modified
            comment.dateModified = Instant.now();

            // Youtube Comment Offline:  Unread
            commentOffline.unread = true;

            // Hash Value
            comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(comment, commentOffline);

            // Validate -> Add -> Update
            return Persist(comment, commentOffline);
        }

        // Update:  Proper Storage
        else
        {
            var oldHashValue = comment.hashValue;
            var newHashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOffline);

            // -> Create Comment History
            if (!oldHashValue.equals(newHashValue))
            {
                EntityResult addResult = null;

                if (persistHistoricalComment)
                {
                    // Create Historical Comment (valid defaults are set for TrackedEntity)
                    var historicalComment = new YoutubeCommentHistorical();

                    // -> ID is consistent for the hierarchy
                    historicalComment.commentId = comment.id;

                    // -> Map properties from current comment
                    historicalComment.text = comment.text;

                    // Add:  YoutubeCommentHistorical
                    addResult = Persist(historicalComment);
                }

                // Map Values: Scalars for the YoutubeComment
                comment = YoutubeEntityMapper.Map(commentData);
                commentOffline = YoutubeEntityMapper.Map(commentOfflineData);

                // Youtube Comment:  Modified
                comment.dateModified = Instant.now();

                // Youtube Comment Offline:  Unread
                commentOffline.unread = true;

                // Hash Value
                comment.hashValue = YoutubeEntityHashCalculator.CreateHashValue(commentData, commentOffline);

                // Validate -> Update (also, the historical comment last)
                var commentResult = Persist(comment, commentOffline);

                if (addResult != null)
                    commentResult.Merge(addResult);

                return commentResult;
            }
            else
                return EntityResult.Default();
        }
    }
}
