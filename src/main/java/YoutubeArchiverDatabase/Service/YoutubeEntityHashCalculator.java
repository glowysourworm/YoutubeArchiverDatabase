package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.util.Objects;

/// Class for calculating hash values based on the entity data that we care about
/// for showing "if the entity has changed". This will be separated from the hash
/// code calculations for the entities themselves so as not to mix up how we're
/// getting and setting the "hashValue" (which relates to the etag).
public final class YoutubeEntityHashCalculator
{
    public static String CreateHashValue(YoutubeChannel channel,  YoutubeChannelOffline offline)
    {
        return CreateHashValue(channel, offline);
    }

    public static String CreateHashValue(YoutubeChat chat,  YoutubeChatOffline offline)
    {
        return CreateHashValue(chat, offline);
    }

    public static String CreateHashValue(YoutubeUser user,  YoutubeUserOffline offline)
    {
        return CreateHashValue(user, offline);
    }

    public static String CreateHashValue(YoutubeVideo video,  YoutubeVideoExtension extension,  YoutubeVideoOffline offline)
    {
        return CreateHashValue(video, extension, offline);
    }

    public static String CreateHashValue(YoutubeComment comment, YoutubeCommentOffline commentOffline)
    {
        return CreateHashValue(comment, commentOffline);
    }

    private static String CreateHashValue(YoutubeArchiverEntityBase...entities)
    {
        Integer result = 0;

        for (var entity : entities)
        {
            var nextHash = CreateHashImpl(entity);

            if (nextHash != null)
                result = Objects.hash(result, nextHash);
        }

        return result.toString();
    }

    private static Integer CreateHashImpl(YoutubeArchiverEntityBase entity)
    {
        try
        {
            Integer hashValue = 0;

            // Entity Fields
            for (var field : entity.getClass().getDeclaredFields())
            {
                // @DataColumn
                var annotation = field.getAnnotation(DataColumn.class);

                // Calculate Hash (true)
                if (annotation != null && annotation.calculateHash())
                {
                    // Append hash
                    Objects.hash(hashValue, field.get(entity));
                }
            }

            return hashValue;
        }
        catch (Exception e)
        {
            ApplicationLog.System()
                          .Trace("Error reflecting entity %1s")
                          .FormatWith(entity.getClass().getSimpleName(), e)
                          .Publish();
            return null;
        }
    }
}
