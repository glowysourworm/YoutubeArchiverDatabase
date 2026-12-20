package YoutubeArchiverDatabase.Model;

public enum SearchFilterFieldOperator
{
    None,
    NumberComparison,
    DateComparison,
    TimeComparison,

    /// Equals by default
    Boolean,

    /// String "contains" by default
    StringFilter
}
