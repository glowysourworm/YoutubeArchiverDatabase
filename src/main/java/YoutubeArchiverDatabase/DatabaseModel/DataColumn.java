package YoutubeArchiverDatabase.DatabaseModel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE})
public @interface DataColumn
{
    boolean defaultColumn() default false;
    String displayName() default "";
    boolean isDefaultSearch() default false;
    int order() default 0;
    String rowStyle() default "";
    String columnStyle() default "";
    boolean required() default false;
    boolean calculateHash() default false;
}
