package YoutubeArchiverDatabase.database.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE})
public @interface SearchColumn
{
    /// Set to true if this is the default column for any text input search
    boolean isDefault() default false;

    /// Set to false if this column is desired as non-searchable
    boolean isSearchable() default true;
}
