package YoutubeArchiverDatabase.Service;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Utility.ApplicationLog;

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
            // Entity Fields
            for (var field : entity.getClass().getDeclaredFields())
            {
                // @DataColumn
                var annotation = field.getAnnotation(DataColumn.class);

                // Required
                if (annotation != null && annotation.required())
                {
                    if (field.getType() == Boolean.class)
                        ValidateBoolean(entity, field.getName(), field.getBoolean(entity));

                    else if (field.getType() == Integer.class)
                        ValidateInteger(entity, field.getName(), field.getInt(entity));

                    else if (field.getType() == Double.class)
                        ValidateDouble(entity, field.getName(), field.getDouble(entity));

                    else if (field.getType() == Instant.class)
                        ValidateInstant(entity, field.getName(), (Instant)field.get(entity));

                    else if (field.getType() == String.class)
                        ValidateString(entity, field.getName(), (String)field.get(entity));

                    else
                        throw new Exception("Unhandled entity field type:  " + field.getType().getSimpleName());
                }
            }

            return true;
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

    private boolean ValidateBoolean(Object entity, String property, Boolean value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s (Boolean) value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean ValidateInteger(Object entity, String property, Integer value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s (Integer) value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
    }
    private boolean ValidateDouble(Object entity, String property, Double value)
    {
        if (value == null)
        {
            this.validationMessage = String.format("%1s %2s (Double) value is null", entity.getClass().getSimpleName(), property);
            return false;
        }
        return true;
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
