package YoutubeArchiverDatabase.DatabaseModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "language", schema = "youtubearchiver")
public class Language extends YoutubeArchiverEntityBase
{
    public Language()
    {

    }
    /// These are in column order! (somehow, this was required.. maybe it was the non-first-column primary key?)
    public Language(String family, String name, String iso6391, String iso6392, String iso6392b)
    {
        this.name = name;
        this.family = family;
        this.iso6391 = iso6391;
        this.iso6392 = iso6392;
        this.iso6392b = iso6392b;
    }

    @Id
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "family", nullable = false, length = 100)
    private String family;

    @Column(name = "iso639_1", nullable = false, length = 100)
    private String iso6391;

    @Column(name = "iso639_2", nullable = false, length = 30)
    private String iso6392;

    @Column(name = "iso639_2B", length = 30)
    private String iso6392b;

    public String getName()
    {
        return name;
    }
    public void setName(String name)
    {
        this.name = name;
    }

    public String getFamily()
    {
        return family;
    }
    public void setFamily(String family)
    {
        this.family = family;
    }

    public String getIso6391()
    {
        return iso6391;
    }
    public void setIso6391(String iso6391)
    {
        this.iso6391 = iso6391;
    }

    public String getIso6392()
    {
        return iso6392;
    }
    public void setIso6392(String iso6392)
    {
        this.iso6392 = iso6392;
    }

    public String getIso6392b()
    {
        return iso6392b;
    }
    public void setIso6392b(String iso6392b)
    {
        this.iso6392b = iso6392b;
    }


    /// This will return the primary key (the use of the base class overlapped with integer primary keys). This
    /// could be changed in the future when the database gets refactored.
    ///
    /// @return Primary key (String)
    @Override
    public String GetId()
    {
        return this.name;
    }
    /// This will be a display name for any derived entity
    @Override
    public String GetName()
    {
        return String.format("%1s - [%2s (%3s)]", this.name, this.family, this.iso6391);
    }
}