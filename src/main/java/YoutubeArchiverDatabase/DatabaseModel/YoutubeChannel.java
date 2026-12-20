package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "youtubechannel", schema = "youtubearchiver")
public class YoutubeChannel extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "onlineEntityId", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = true)
    public String onlineEntityId;

    @Column(name = "description", length = 10000)
    @DataColumn(required = true,  calculateHash = true)
    public String description;

    @Column(name = "followerCount")
    @DataColumn(required = true,  calculateHash = true)
    public Integer followerCount;

    @Column(name = "verified")
    @DataColumn(required = true,  calculateHash = true)
    public Boolean verified;

    @Column(name = "title", nullable = false, length = 500)
    @DataColumn(required = true,  calculateHash = true)
    public String title;

    @Column(name = "thumbnailURL", length = 3000)
    @DataColumn(required = true,  calculateHash = true)
    public String thumbnailURL;

    @Column(name = "bannerURL", length = 3000)
    @DataColumn(required = true,  calculateHash = true)
    public String bannerURL;

    @Column(name = "subscribed")
    @DataColumn(required = true,  calculateHash = true)
    public Boolean subscribed;

    @Column(name = "owned")
    @DataColumn(required = true,  calculateHash = true)
    public Boolean owned;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.onlineEntityId;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.title;
    }
}