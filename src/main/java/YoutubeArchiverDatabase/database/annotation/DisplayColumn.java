package YoutubeArchiverDatabase.database.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE})
public @interface DisplayColumn
{
    /// Display name to show on the UI
    String displayName() default "";

    /// Set to true to display the column in the search results
    boolean isDisplayColumn() default false;

    /// Display order for the column. This should start at zero and increment by one.
    int order() default 0;
}
