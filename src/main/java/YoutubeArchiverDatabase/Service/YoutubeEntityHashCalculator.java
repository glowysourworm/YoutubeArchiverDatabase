package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.DataColumn;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

import java.util.Objects;

/// Class for calculating hash values based on the entity data that we care about
/// for showing "if the entity has changed". This will be separated from the hash
/// code calculations for the entities themselves so as not to mix up how we're
/// getting and setting the "hashValue" (which relates to the etag).
public final class YoutubeEntityHashCalculator
{
    public static String CreateHashValue(YoutubeArchiverEntityBase entity)
    {
        if (entity.getClass().isAssignableFrom(YoutubeArchiverViewBase.class))
            throw new IllegalArgumentException("Trying to create hash value for a view entity - which is readonly");
        else
            return CreateHashImpl(entity);
    }

    private static String CreateHashImpl(YoutubeArchiverEntityBase entity)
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

            return hashValue.toString();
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
