package YoutubeArchiverDatabase.service;

import YoutubeArchiverDatabase.utility.ApplicationLog;
import YoutubeArchiverDatabase.database.annotation.DataColumn;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;

import java.time.Instant;

public class YoutubeEntityValidator
{
    private String validationMessage;

    public YoutubeEntityValidator()
    {
        this.validationMessage = "";
    }

    /// Return last validation message and defaults to empty string
    public String GetLastValidationMessage()
    {
        return this.validationMessage;
    }

    public <T extends YoutubeArchiverEntityBase> boolean Validate(T entity)
    {
        if (entity.getClass().isAssignableFrom(YoutubeArchiverViewBase.class))
            throw new IllegalArgumentException("Trying to validate an entity view. Entity views are read-only.");
        else
            return ValidateImpl(entity);
    }

    private <T extends YoutubeArchiverEntityBase> boolean ValidateImpl(T entity)
    {
        try
        {
            var valid = true;

            // Entity Fields
            for (var field : entity.getClass().getDeclaredFields())
            {
                if (!valid)
                    break;

                // @DataColumn
                var annotation = field.getAnnotation(DataColumn.class);

                // Required
                if (annotation != null && annotation.required())
                {
                    // NULLS:  Each "get" method on the field has issues with boxing. So, it's
                    //         first validated as "not null". Most field issues are related to
                    //         boxing:  Boolean, Integer, Double, Long, ...
                    //

                    // Required:  Field cannot be null
                    if (field.get(entity) == null)
                    {
                        this.validationMessage = String.format("%1s %2s value is null", entity.getClass().getSimpleName(), field.getName());
                        return false;
                    }

                    // Type Checking:  Continue with the branch statement to make sure we cover all
                    //                 of our entity fields. Most issues are just null references.
                    else if (field.getType() == Boolean.class)
                        valid &= true;

                    else if (field.getType() == Integer.class)
                        valid &= true;

                    else if (field.getType() == Double.class)
                        valid &= true;

                    else if (field.getType() == Instant.class)
                        valid &= ValidateInstant(entity, field.getName(), (Instant)field.get(entity));

                    else if (field.getType() == String.class)
                        valid &= ValidateString(entity, field.getName(), (String)field.get(entity));

                    else
                        throw new Exception("Unhandled entity field type:  " + field.getType().getSimpleName());
                }
            }

            return valid;
        }
        catch (Exception e)
        {
            ApplicationLog.System()
                          .Trace("Error reflecting entity %1s")
                          .FormatWith(entity.getClass().getSimpleName(), e)
                          .Publish();
            return false;
        }
    }

    private boolean ValidateInstant(Object entity, String property, Instant value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean ValidateString(Object entity, String property, String value)
    {
        if (value == null || value.isBlank())
        {
            this.validationMessage = String.format("%1s %2s value is null or invalid", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
}
