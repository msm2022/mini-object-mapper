package one.project.mapper.introspection;

import one.project.mapper.annotation.IgnoreMapping;
import one.project.mapper.annotation.MappingProperty;
import one.project.mapper.annotation.MappingVisibility;
import one.project.mapper.configuration.*;
import one.project.mapper.exception.MappingException;

import java.lang.reflect.*;
import java.net.URI;
import java.net.URL;
import java.time.temporal.TemporalAccessor;
import java.util.*;

public class ObjectInspector {

    public Field[] getMappableFields(Class<?> clazz,
                                      MappingConfig mappingConfig) {
        VisibilityLevel visibilityLevel = getVisibilityLevel(clazz, mappingConfig);

        return Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> isFieldEligible(field, mappingConfig))
                .filter(field -> isFieldVisible(field, visibilityLevel))
                .toArray(Field[]::new);
    }

    private boolean isFieldEligible(Field field,
                                    MappingConfig mappingConfig) {
        // Ignore explicitly excluded fields
        if (field.isAnnotationPresent(IgnoreMapping.class))
            return false;

        if (field.isAnnotationPresent(MappingProperty.class))
            return true;

        // Check special field modifiers
        int modifiers = field.getModifiers();
        if (Modifier.isStatic(modifiers) && mappingConfig.isIgnoreStaticFields())
            return false;

        if (Modifier.isTransient(modifiers) && mappingConfig.isIgnoreTransientFields())
            return false;

        if (field.isSynthetic() && mappingConfig.isIgnoreSyntheticFields())
            return false;

        return true;
    }

    private boolean isFieldVisible(
            Field field,
            VisibilityLevel visibilityLevel) {

        return visibilityLevel.isVisible(field);
    }

    VisibilityLevel getVisibilityLevel(Class<?> clazz,
                                       MappingConfig mappingConfig) {
        MappingVisibility annotation =
                clazz.getAnnotation(MappingVisibility.class);

        return annotation != null
                ? annotation.value()
                : mappingConfig.getVisibilityLevel();
    }

    public boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type.isEnum()
                || type == String.class
                || type == Boolean.class
                || type == Character.class
                || Number.class.isAssignableFrom(type)
                || type == UUID.class
                || type == URI.class
                || type == URL.class
                || Date.class.isAssignableFrom(type)
                || TemporalAccessor.class.isAssignableFrom(type)
                || type == Class.class;
    }

    public String getFieldName(Field field) {
        MappingProperty annotation = field.getAnnotation(MappingProperty.class);
        if (annotation != null && !annotation.name().isBlank())
            return annotation.name().trim();
        return field.getName();
    }

    public Object getFieldValue(Field field, Object target) throws MappingException {
        try {
            if (!field.canAccess(
                    Modifier.isStatic(field.getModifiers()) ? null : target)
                    && !field.trySetAccessible()) {

                throw new MappingException(
                        "Cannot access field: " + field.getName()
                );
            }

            return field.get(
                    Modifier.isStatic(field.getModifiers()) ? null : target
            );

        } catch (IllegalAccessException | SecurityException e) {
            throw new MappingException(
                    "Cannot access value of field: " + field.getName(),
                    e
            );
        }
    }

    public void setValue(Field field, Object target, Object value)
            throws MappingException {

        if(!field.trySetAccessible()){
            throw new MappingException(
                    "Cannot access field: " + field.getName()
            );
        }

        try {
            field.setAccessible(true);
            field.set(target, value);
        }catch (IllegalAccessException | SecurityException e) {
            throw new MappingException(
                    "Cannot set the value for field: " + field.getName(),
                    e
            );
        }

    }

    public String getParameterName(Parameter parameter) {
        MappingProperty annotation = parameter.getAnnotation(MappingProperty.class);
        if (annotation != null && !annotation.name().isBlank())
            return annotation.name().trim();
        return parameter.getName();
    }
}
