package YoutubeArchiverDatabase.database.model;

import YoutubeArchiverDatabase.database.annotation.DataColumn;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;

@Entity
@Access(AccessType.FIELD)
@Table(name = "language", schema = "youtubearchiver")
public class Language extends YoutubeArchiverEntityBase
{
    @JsonCreator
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
    @DataColumn(required = true,  calculateHash = true)
    public String name;

    @Column(name = "family", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String family;

    @Column(name = "iso639_1", nullable = false, length = 100)
    @DataColumn(required = true,  calculateHash = false)
    public String iso6391;

    @Column(name = "iso639_2", nullable = false, length = 30)
    @DataColumn(required = true,  calculateHash = false)
    public String iso6392;

    @Column(name = "iso639_2B", length = 30)
    @DataColumn(required = false,  calculateHash = false)
    public String iso6392b;

    @Override
    public String GetId()
    {
        return this.name;
    }

    @Override
    public String GetName()
    {
        return this.name + " (" + this.iso6391 + ")" +  " " + this.family;
    }
}