package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "youtubeuser", schema = "youtubearchiver")
public class YoutubeUser extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    private String onlineEntityId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "userIconURL", length = 3000)
    private String userIconURL;

    @Column(name = "verified", nullable = false)
    private Boolean verified;

    public String getOnlineEntityId()
    {
        return onlineEntityId;
    }

    public void setOnlineEntityId(String onlineEntityId)
    {
        this.onlineEntityId = onlineEntityId;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getUserIconURL()
    {
        return userIconURL;
    }

    public void setUserIconURL(String userIconURL)
    {
        this.userIconURL = userIconURL;
    }

    public Boolean getVerified()
    {
        return verified;
    }

    public void setVerified(Boolean verified)
    {
        this.verified = verified;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getOnlineEntityId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.getName();
    }
}