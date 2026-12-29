package YoutubeArchiverDatabase.database.model;

import java.time.Instant;

public abstract class YoutubeArchiverViewBase extends YoutubeArchiverEntityBase
{
    // Tracking

    public abstract Instant getDateCreated();
    public abstract Instant getDateModified();
    public abstract Instant getDateDeleted();

    // Offline

    public abstract Boolean getUnread();
    public abstract Boolean getImportant();
    public abstract Boolean getSuspicious();
    public abstract Boolean getMalicious();
    public abstract Instant getDateDeletedOnline();
}
