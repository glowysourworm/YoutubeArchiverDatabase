package YoutubeArchiverDatabase.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "youtubechannel", schema = "youtubearchiver")
public class YoutubeChannel extends YoutubeArchiverTrackedEntity
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "name", length = 500)
    private String name;

    @Column(name = "imageURL", length = 3000)
    private String imageURL;

    @Column(name = "description", length = 10000)
    private String description;

    @Column(name = "followerCount")
    private Integer followerCount;

    @Column(name = "verified")
    private Boolean verified;

    @Column(name = "hashValue", nullable = false, length = 1000)
    private String hashValue;

    @Column(name = "apiCreated", nullable = false)
    private Boolean apiCreated;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted;

    @Column(name = "deletedOnline", nullable = false)
    private Boolean deletedOnline;

    @Column(name = "dateCreated", nullable = false)
    private Instant dateCreated;

    @Column(name = "dateModified")
    private Instant dateModified;

    @Column(name = "dateDeletedOnline")
    private Instant dateDeletedOnline;

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getFollowerCount() {
        return followerCount;
    }

    public void setFollowerCount(Integer followerCount) {
        this.followerCount = followerCount;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    @Override
    public String getHashValue() {
        return hashValue;
    }

    @Override
    public void setHashValue(String hashValue) {
        this.hashValue = hashValue;
    }

    public Boolean getApiCreated() {
        return apiCreated;
    }

    public void setApiCreated(Boolean apiCreated) {
        this.apiCreated = apiCreated;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public Boolean getDeletedOnline() {
        return deletedOnline;
    }

    public void setDeletedOnline(Boolean deletedOnline) {
        this.deletedOnline = deletedOnline;
    }

    public Instant getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Instant dateCreated) {
        this.dateCreated = dateCreated;
    }

    public Instant getDateModified() {
        return dateModified;
    }

    public void setDateModified(Instant dateModified) {
        this.dateModified = dateModified;
    }

    public Instant getDateDeletedOnline() {
        return dateDeletedOnline;
    }

    public void setDateDeletedOnline(Instant dateDeletedOnline) {
        this.dateDeletedOnline = dateDeletedOnline;
    }

    @Override
    public String GetName()
    {
        return this.getName();
    }

    public Boolean isLocal()
    {
        return false;
    }
}