package YoutubeArchiverDatabase.DatabaseModel;

import java.time.Instant;

public abstract class YoutubeArchiverViewBase extends YoutubeArchiverEntityBase
{
    // Tracked Entity

    public abstract Boolean getApiCreated();
    public abstract Instant getDateCreated();
    public abstract Instant getDateModified();
    public abstract Instant getDateDeleted();

    // Online Entity

    public abstract Boolean getUnread();
    public abstract Boolean getImportant();
    public abstract Boolean getSuspicious();
    public abstract Boolean getMalicious();
    public abstract Instant getDateDeletedOnline();
}
