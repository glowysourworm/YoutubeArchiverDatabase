package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubecommenthistorical", schema = "youtubearchiver")
public class YoutubeCommentHistorical extends YoutubeArchiverEntityBase
{
    @Id
    @ColumnDefault("''")
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String trackedEntityId;

    @Column(name = "commentId", nullable = false)
    @DataColumn(required = true,  calculateHash = false)
    public String commentId;

    @Column(name = "text", length = 10000)
    @DataColumn(required = true,  calculateHash = true)
    public String text;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.trackedEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.commentId;
    }

}