package YoutubeArchiverDatabase.database.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE})
public @interface BooleanCssStyle
{
    /// Extra row style css class to apply to this row if the related search is true
    String rowStyle() default "";

    /// Extra column style css class to apply to this row if the related search is true
    String columnStyle() default "";
}
