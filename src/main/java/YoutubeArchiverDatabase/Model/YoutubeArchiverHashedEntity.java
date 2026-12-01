package YoutubeArchiverDatabase.Model;

/// Specifies that the base class of entity has a hashValue property
public abstract class YoutubeArchiverHashedEntity extends YoutubeArchiverEntityBase
{
    public abstract String getHashValue();
    public abstract void setHashValue(String hashValue);
}
