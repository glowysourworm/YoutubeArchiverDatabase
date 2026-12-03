package YoutubeArchiverDatabase.Model;

import java.time.Instant;

public abstract class YoutubeArchiverTrackedEntity extends YoutubeArchiverHashedEntity
{
    public abstract Instant getDateCreated();
    public abstract Instant getDateModified();
    public abstract Boolean getDeleted();
    public abstract Boolean getDeletedOnline();
    public abstract Boolean getApiCreated();

    /// Returns true if this is offline data entity not associated with any online
    /// web services.
    public abstract Boolean isLocal();
}
