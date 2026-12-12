package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Table(name = "searchfilter", schema = "youtubearchiver")
public class SearchFilter extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    @Column(name = "filterTypeName", length = 50)
    private String filterTypeName;
    @Lob
    @Column(name = "filterJson", nullable = false)
    private String filterJson;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }
    public String getName()
    {
        return name;
    }
    public void setName(String name)
    {
        this.name = name;
    }
    public String getFilterTypeName()
    {
        return filterTypeName;
    }
    public void setFilterTypeName(String filterTypeName)
    {
        this.filterTypeName = filterTypeName;
    }
    public String getFilterJson()
    {
        return filterJson;
    }
    public void setFilterJson(String filterJson)
    {
        this.filterJson = filterJson;
    }

    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.getId();
    }

    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return this.id;
    }
}