package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "localcomment", schema = "youtubearchiver")
public class LocalComment extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "trackedEntityId", nullable = false, length = 100)
    private String trackedEntityId;

    @ColumnDefault("''")
    @Column(name = "attachedTrackedEntityId", nullable = false)
    private String attachedTrackedEntityId;

    @Column(name = "important", nullable = false)
    private Boolean important;

    @Column(name = "text", length = 10000)
    private String text;

    public String getTrackedEntityId()
    {
        return trackedEntityId;
    }

    public void setTrackedEntityId(String trackedEntityId)
    {
        this.trackedEntityId = trackedEntityId;
    }

    public String getAttachedTrackedEntityId()
    {
        return attachedTrackedEntityId;
    }

    public void setAttachedTrackedEntityId(String attachedTrackedEntityId)
    {
        this.attachedTrackedEntityId = attachedTrackedEntityId;
    }

    public Boolean getImportant()
    {
        return important;
    }

    public void setImportant(Boolean important)
    {
        this.important = important;
    }

    public String getText()
    {
        return text;
    }

    public void setText(String text)
    {
        this.text = text;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getTrackedEntityId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return "";
    }
}