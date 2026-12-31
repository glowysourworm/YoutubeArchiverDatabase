package YoutubeArchiverDatabase.utility;

import YoutubeArchiverDatabase.exception.UnhandledTypeException;

import java.lang.reflect.*;

public class TypeHelper
{
    @SuppressWarnings("unchecked")
    public static <T> Class<T> GetClass(Type type)
    {
        if (type instanceof Class<?>)
        {
            // Standard class (e.g., String.class)
            return (Class<T>) type;
        }
        else if (type instanceof ParameterizedType parameterizedType)
        {
            // Generic type (e.g., List<String> -> returns List.class)
            return (Class<T>) parameterizedType.getRawType();
        }
        else if (type instanceof GenericArrayType arrayType)
        {
            // Generic array (e.g., T[] or List<String>[])
            Class<?> componentClass = GetClass(arrayType.getGenericComponentType());
            return (Class<T>) Array.newInstance(componentClass, 0).getClass();
        }
        else if (type instanceof TypeVariable<?> typeVariable)
        {
            // Unresolved type variable (e.g., T extends Number -> returns Number.class)
            Type[] bounds = typeVariable.getBounds();
            return bounds.length > 0 ? GetClass(bounds[0]) : (Class<T>) Object.class;
        }
        else if (type instanceof WildcardType wildcardType)
        {
            // Wildcard (e.g., ? extends Number -> returns Number.class)
            Type[] upperBounds = wildcardType.getUpperBounds();
            return upperBounds.length > 0 ? GetClass(upperBounds[0]) : (Class<T>) Object.class;
        }
        else
            throw new UnhandledTypeException("Unhandled Type (for generic casting): " + type);
    }
}
