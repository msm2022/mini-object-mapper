package one.project.mapper.introspection;

import java.lang.reflect.*;
import java.util.Objects;

public record Property(
        String name,
        Object value,
        Field field,
        TypeDescriptor typeDescriptor) {

    public static Property fromField(String name, Object value, Field field) {
        TypeDescriptor typeDescriptor = TypeDescriptor.from(field.getGenericType(), value);
        Objects.requireNonNull(name);
        Objects.requireNonNull(field);

        return new Property(
                name,
                value,
                field,
                typeDescriptor
        );
    }

}
