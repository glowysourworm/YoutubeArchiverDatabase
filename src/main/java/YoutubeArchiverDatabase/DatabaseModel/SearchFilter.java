package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "searchfilter", schema = "youtubearchiver")
public class SearchFilter extends YoutubeArchiverEntityBase
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    @DataColumn(required = true, calculateHash = false)
    public String id;

    @Column(name = "name", nullable = false, length = 50)
    @DataColumn(required = true, calculateHash = true)
    public String name;

    @Column(name = "filterTypeName", length = 50)
    @DataColumn(required = false, calculateHash = true)
    public String filterTypeName;

    @Lob
    @Column(name = "filterJson", nullable = false)
    @DataColumn(required = true, calculateHash = true)
    public String filterJson;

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
        return this.name;
    }
}