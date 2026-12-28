package YoutubeArchiverDatabase.DatabaseModel;

import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.google.api.client.util.DateTime;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "channelview", schema = "youtubearchiver")
public class ChannelView extends YoutubeArchiverViewBase
{
    @JsonCreator
    public ChannelView()
    {
        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
        this.dateModified = Instant.now();
        this.dateCreated = Instant.now();
        this.dateDeleted = null;
        this.dateDeletedOnline = null;
        this.description = "";
        this.followerCount = 0;
        this.verified = false;
        this.title = "";
        this.thumbnailURL = null;
        this.bannerURL = null;
        this.subscribed = false;
        this.owned = false;
        this.note = null;
    }
    public ChannelView(String id,
                       String title,
                       String name,
                       String description,
                       String thumbnailURL,
                       String bannerURL,
                       Boolean subscribed,
                       Boolean verified,
                       Boolean owned,
                       DateTime dateCreated,
                       int followerCount)
    {
        this.id = id;
        this.name = name;
        this.title = title;
        this.description = description;
        this.thumbnailURL = thumbnailURL;
        this.bannerURL = bannerURL;
        this.subscribed = subscribed;
        this.verified = verified;
        this.owned = owned;
        this.dateCreated = DateTimeHelpers.ToInstant(dateCreated);
        this.dateModified = DateTimeHelpers.ToInstant(dateCreated);
        this.followerCount = followerCount;

        this.unread = false;
        this.important = false;
        this.suspicious = false;
        this.malicious = false;
        this.dateDeleted = null;
        this.dateDeletedOnline = null;
        this.description = null;
        this.thumbnailURL = null;
        this.bannerURL = null;
        this.note = null;
    }

    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(displayName = "Id")
    public String id;

    @Column(name = "name", nullable = false, length = 100)
    @DataColumn(displayName = "Name")
    public String name;

    @Column(name = "unread", nullable = false)
    @DataColumn(displayName = "Unread", rowStyle = "unread")
    public Boolean unread;

    @Column(name = "important", nullable = false)
    @DataColumn(displayName = "Important", rowStyle = "important")
    public Boolean important;

    @Column(name = "suspicious", nullable = false)
    @DataColumn(displayName = "Suspicious", rowStyle = "suspicious")
    public Boolean suspicious;

    @Column(name = "malicious", nullable = false)
    @DataColumn(displayName = "Malicious", rowStyle = "malicious")
    public Boolean malicious;

    @Column(name = "dateDeletedOnline")
    @DataColumn(displayName = "Date Deleted Online")
    public Instant dateDeletedOnline;

    @Column(name = "dateCreated", nullable = false)
    @DataColumn(displayName = "Date Created", defaultColumn = true, order = 1)
    public Instant dateCreated;

    @Column(name = "dateModified", nullable = false)
    @DataColumn(displayName = "Date Modified", defaultColumn = true, order = 2)
    public Instant dateModified;

    @Column(name = "dateDeleted")
    @DataColumn(displayName = "Date Deleted")
    public Instant dateDeleted;

    @Column(name = "hashValue", nullable = false, length = 1000)
    @DataColumn(displayName = "Hash Value")
    public String hashValue;

    @Column(name = "channelOwnerId", nullable = true, length = 100)
    @DataColumn(displayName = "Owner Id")
    public String channelOwnerId;

    @Column(name = "channelOwnerName", nullable = true, length = 100)
    @DataColumn(displayName = "Owner Name")
    public String channelOwnerName;

    @Column(name = "channelOwnerIconURL", nullable = true, length = 3000)
    @DataColumn(displayName = "Owner Icon URL")
    public String channelOwnerIconURL;

    @Column(name = "description", length = 10000)
    @DataColumn(displayName = "Description")
    public String description;

    @Column(name = "followerCount")
    @DataColumn(displayName = "Followers")
    public Integer followerCount;

    @Column(name = "verified")
    @DataColumn(displayName = "Verified")
    public Boolean verified;

    @Column(name = "title", nullable = false, length = 500)
    @DataColumn(displayName = "Title", defaultColumn = true, order = 0, isDefaultSearch = true)
    public String title;

    @Column(name = "thumbnailURL", length = 3000)
    @DataColumn(displayName = "Thumbnail")
    public String thumbnailURL;

    @Column(name = "bannerURL", length = 3000)
    @DataColumn(displayName = "Banner")
    public String bannerURL;

    @Column(name = "subscribed")
    @DataColumn(displayName = "Subscribed", rowStyle = "subscribed")
    public Boolean subscribed;

    @Column(name = "owned")
    @DataColumn(displayName = "Owned", rowStyle = "owned")
    public Boolean owned;

    @Column(name = "note", length = 1000)
    @DataColumn(displayName = "Note")
    public String note;

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.id;
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.title;
    }

    @Override
    public Instant getDateCreated()
    {
        return this.dateCreated;
    }

    @Override
    public Instant getDateModified()
    {
        return this.dateModified;
    }

    @Override
    public Instant getDateDeleted()
    {
        return this.dateDeleted;
    }

    @Override
    public Boolean getUnread()
    {
        return this.unread;
    }

    @Override
    public Boolean getImportant()
    {
        return this.important;
    }

    @Override
    public Boolean getSuspicious()
    {
        return this.suspicious;
    }

    @Override
    public Boolean getMalicious()
    {
        return this.malicious;
    }

    @Override
    public Instant getDateDeletedOnline()
    {
        return this.dateDeletedOnline;
    }
}