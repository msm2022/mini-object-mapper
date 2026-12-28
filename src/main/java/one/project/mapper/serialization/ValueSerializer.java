package one.project.mapper.serialization;

import one.project.mapper.configuration.CustomConverter;
import one.project.mapper.configuration.*;
import one.project.mapper.exception.MappingException;
import one.project.mapper.introspection.ObjectInspector;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;


public class ValueSerializer {

    private final ObjectInspector inspector;

    public ValueSerializer(ObjectInspector inspector) {
        this.inspector = Objects.requireNonNull(inspector);
    }

    public Map<Object, Object> serialize(Object inputObject,
                                             MappingConfig mappingConfig)
            throws MappingException {
        SerializationContext context = new SerializationContext(mappingConfig);
        validateInputObject(inputObject);

        Object result = convertValue(
                inputObject,
                context
        );

        if (!(result instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(
                    "Root object must be a complex object"
            );
        }

        @SuppressWarnings("unchecked")
        Map<Object, Object> mappedObject =
                (Map<Object, Object>) result;

        return mappedObject;
    }

    private void validateInputObject(Object inputObject)
            throws MappingException {
        if (inputObject == null) {
            throw new MappingException(
                    "Mapping object cannot be null!"
            );
        }

        Class<?> type = inputObject.getClass();
        if (inspector.isSimpleType(type)
                || type.isArray()
                || inputObject instanceof Collection<?>
                || inputObject instanceof Map<?, ?>
                || inputObject instanceof Optional<?>) {

            throw new MappingException(
                    "Root object must be a complex object!"
            );
        }
    }


    private Object convertValue(Object value,
                                SerializationContext context
                                    ) throws MappingException {
        // Null
        if (value == null) {
            return null;
        }

        Class<?> type = value.getClass();

        // Custom convertors
        CustomConverter converter = context.getConfig().getCustomConverter(type);
        if (converter != null) {
            return callCustomConverter(value, converter);
        }

        // Simple types
        if (inspector.isSimpleType(type)) {
            return value;
        }

        // Circular reference detection
        if (!context.enter(value)) {
            throw new MappingException(
                    "Circular reference detected: "
                            + type.getName()
            );
        }

        try {
            // Arrays
            if (type.isArray()) {
                return convertArray(value, context);
            }

            // Collections
            if (value instanceof Collection<?> collection) {
                return convertCollection(collection, context);
            }

            // Maps
            if (value instanceof Map<?, ?> map) {
                return convertMap(map, context);
            }

            // Optional
            if (value instanceof Optional<?> optional) {
                return convertOptional(optional, context);
            }

            // Complex objects
            return convertObject(value, context);

        } finally {
            context.exit(value);
        }
    }
    private List<Object> convertArray(
            Object array,
            SerializationContext context) throws MappingException {

        int length = Array.getLength(array);

        List<Object> result = new ArrayList<>(length);

        for (int i = 0; i < length; i++) {
            Object element = Array.get(array, i);

            result.add(convertValue(element, context));
        }

        return result;
    }


    private List<Object> convertCollection(
            Collection<?> collection,
            SerializationContext context)
            throws MappingException {

        List<Object> result = new ArrayList<>(collection.size());

        for (Object element : collection) {
            result.add(convertValue(element, context));
        }

        return result;
    }


    private Map<Object, Object> convertMap(
            Map<?, ?> map,
            SerializationContext context) throws MappingException {

        Map<Object, Object> result = new LinkedHashMap<>();

        for (Map.Entry<?, ?> entry : map.entrySet()) {

            Object key = entry.getKey();
            Object value = entry.getValue();

            result.put(
                    convertValue(key, context),
                    convertValue(value, context)
            );
        }

        return result;
    }

    private Object convertOptional(
            Optional<?> optional,
            SerializationContext context)
    throws MappingException{
        return  convertValue(optional.orElse(null), context);

    }

    private Map<String, Object> convertObject(
            Object object,
            SerializationContext context) throws MappingException {

        Map<String, Object> result = new LinkedHashMap<>();

        Class<?> currentClass = object.getClass();

        // Include inherited fields as well.
        while (currentClass != null
                && currentClass != Object.class) {

            Field[] visibleFields = inspector.getMappableFields(currentClass, context.getConfig());

            for (Field field : visibleFields) {
                try {
                    String fieldName = inspector.getFieldName(field);
                    if (!result.containsKey(fieldName)) {
                        Object fieldValue = inspector.getFieldValue(field, object);
                        result.put(
                                fieldName,
                                convertValue(fieldValue, context)
                        );
                    }
                }catch (MappingException e){
                    handleMappingException(e, context);
                }
            }

            currentClass = currentClass.getSuperclass();
        }

        return result;
    }

    private void handleMappingException(MappingException e, SerializationContext context)
            throws MappingException{
        if(context.getConfig().isIgnoreFailedMappingFields())
            System.out.println(e.getMessage());
        else
            throw e;
    }

    private Object callCustomConverter(Object value, CustomConverter converter)
            throws MappingException {
        try {
            return converter.convert(value);
        }catch (Exception e){
            throw new MappingException(
                    "Custom converter failed for type: "
                            + (value == null ? "null" : value.getClass().getName()),
                    e);
        }
    }


}
