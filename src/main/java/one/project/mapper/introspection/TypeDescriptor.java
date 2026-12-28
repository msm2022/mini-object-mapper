package one.project.mapper.introspection;

import java.lang.reflect.*;

public record TypeDescriptor(
        Class<?> rawType,
        Type[] typeArguments) {

    public static TypeDescriptor from(Type type, Object value) {
        if (type == null) {
            return new TypeDescriptor(
                    value != null ? value.getClass() : null,
                    null
            );
        }

        if (type instanceof Class<?> clazz) {
            return new TypeDescriptor(clazz, null);
        }

        if (type instanceof ParameterizedType parameterizedType) {
            return new TypeDescriptor(
                    (Class<?>) parameterizedType.getRawType(),
                    parameterizedType.getActualTypeArguments()
            );
        }

        if (type instanceof TypeVariable<?>) {
            return new TypeDescriptor(
                    value != null ? value.getClass() : null,
                    null
            );
        }

        if (type instanceof WildcardType) {
            return new TypeDescriptor(
                    value != null ? value.getClass() : null,
                    null
            );
        }

        if (type instanceof GenericArrayType) {
            throw new UnsupportedOperationException(
                    "Generic arrays are not supported yet."
            );
        }

        throw new IllegalArgumentException(
                "Unsupported type: " + type
        );
    }
}
