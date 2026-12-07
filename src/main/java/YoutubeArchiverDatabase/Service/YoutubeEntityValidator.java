package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.Model.YoutubeChat;

public class YoutubeEntityValidator
{
    public static boolean Validate(YoutubeChat entity)
    {
        return entity != null &&
               entity.GetId() != null &&
               entity.getVideo() != null &&
               entity.getVideo().GetId() != null &&
               entity.getUserSimpleName() != null &&
               entity.getMessage() != null;
    }
}
