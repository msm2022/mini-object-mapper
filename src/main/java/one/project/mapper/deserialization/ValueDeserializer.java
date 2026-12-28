package one.project.mapper.deserialization;

import one.project.mapper.configuration.CustomConverter;
import one.project.mapper.configuration.MappingConfig;
import one.project.mapper.exception.CreationException;
import one.project.mapper.exception.MappingException;
import one.project.mapper.introspection.ObjectInspector;
import one.project.mapper.introspection.Property;
import one.project.mapper.introspection.TypeDescriptor;

import java.lang.reflect.*;
import java.util.*;

public class ValueDeserializer {

    private final ObjectInspector inspector = new ObjectInspector();
    private final CreationResolver resolver = new CreationResolver(new ObjectCreator());

    public <T> T deserialize(Map<Object, Object> inputMap,
                             Class<T> targetType,
                             MappingConfig mappingConfig)
            throws MappingException {
        if (inputMap == null)
            throw new IllegalArgumentException(
                    "Object cannot be null"
            );
        if (targetType == null)
            throw new IllegalArgumentException(
                    "TargetType cannot be null"
            );

        DeserializationContext context = new DeserializationContext(mappingConfig);
        return convertComplexObject(inputMap, targetType, context);
    }

    private <T> T convertComplexObject(Map<Object, Object> inputMap,
                                       Class<T> targetType,
                                       DeserializationContext context)
            throws MappingException {
        try {
            T result = resolver.instantiateObject(
                    targetType,
                    constructor -> resolveConstructorArguments(
                            constructor, inputMap, context
                    )
            );
            Class<?> currentClass = targetType;
            // Include inherited fields as well.
            while (currentClass != null
                    && currentClass != Object.class) {

                List<Property> mappableProperties = getMappableProperties(currentClass, inputMap, context);
                fillObject(mappableProperties, result, context);

                currentClass = currentClass.getSuperclass();
            }
            return result;
        } catch (CreationException e) {
            handleCreationException(e, context);
            return null;
        }
    }

    private List<Property> getMappableProperties(Class<?> clazz,
                                                Map<Object, Object> inputMap,
                                                DeserializationContext context)
            throws MappingException {
        Field[] visibleFields = inspector.getMappableFields(clazz, context.getConfig());
        List<Property> mappableProperties = new ArrayList<Property>();

        for (Field field : visibleFields) {
            try {
                if (!field.trySetAccessible()) {
                    throw new IllegalAccessException(
                            "Cannot access field: "
                                    + field.getName()
                    );
                }

                String fieldName = inspector.getFieldName(field);
                if (inputMap.containsKey(fieldName)) {
                    Object rawValue = inputMap.get(fieldName);
                    Property property = Property.fromField(fieldName, rawValue, field);
                    mappableProperties.add(property);
                }

            } catch (IllegalAccessException e) {
                throw new MappingException(
                        "Failed to map field: "
                                + field.getName(),
                        e
                );
            }
        }
        return mappableProperties;
    }

    private <T> void fillObject(List<Property> mappableProperties,
                                T result,
                                DeserializationContext context)
            throws MappingException {
        for (Property property : mappableProperties) {
            try {
                Object convertedValue =
                        revertValue(property.value(), property.typeDescriptor(), context);
                inspector.setValue(property.field(), result, convertedValue);
            } catch (MappingException e){
                handleMappingException(e, context);
            }
        }
    }

    private Object revertValue(Object value,
                               TypeDescriptor typeDescriptor,
                               DeserializationContext context
    ) throws MappingException {
        Class<?> rawType = typeDescriptor.rawType();
        Type[] typeArguments = typeDescriptor.typeArguments();
        // Null
        if (value == null) {
            return null;
        }

        //custom convertors
        CustomConverter converter = context.getConfig().getCustomConverter(rawType);
        if (converter != null) {
            return callCustomConverter(value, converter);
        }

        //collection
        if(Collection.class.isAssignableFrom(rawType))
            return convertCollection(
                    value,
                    rawType,
                    typeArguments == null? null: typeArguments[0],
                    context);

        //map
        if(Map.class.isAssignableFrom(rawType))
            return convertMap(value, rawType, typeArguments, context);

        //optional
        if(Optional.class.isAssignableFrom(rawType))
            return convertOptional(
                    value,
                    rawType,
                    typeArguments == null? null: typeArguments[0],
                    context);

        //array
        if(rawType.isArray())
            return convertArray(value, rawType, context);

        // Simple types
        if (inspector.isSimpleType(rawType))
            return convertSimpleValue(value, rawType);

        if(Object.class == rawType)
            return convertObject(value, context);

        //Complex objects
        return convertComplexObject((Map<Object, Object>) value, rawType, context);

    }

    private Object convertObject(Object value, DeserializationContext context)
            throws MappingException {
        TypeDescriptor typeDescriptor = TypeDescriptor.from(value.getClass(), value);
        return revertValue(value, typeDescriptor, context);
    }

    private Object convertCollection(
            Object value,
            Class<?> collectionType,
            Type elementType,
            DeserializationContext context)
            throws MappingException {

        try {
            Collection<Object> result = resolver.createCollection(collectionType);

            Collection<?> source = (Collection<?>) value;

            for (Object element : source) {
                TypeDescriptor typeDescriptor = TypeDescriptor.from(elementType, element);
                Object convertedElement = revertValue(
                        element,
                        typeDescriptor,
                        context
                );

                result.add(convertedElement);
            }

            return result;
        }catch (CreationException e){
            handleCreationException(e, context);
            return null;
        }
    }

    private Object convertMap(
            Object value,
            Class<?> mapType,
            Type[] elementTypes,
            DeserializationContext context)
            throws MappingException {
        try {

            Map<Object, Object> result = resolver.createMap(mapType);
            Map<?, ?> source = (Map<?, ?>) value;

            for (Map.Entry<?, ?> entry : source.entrySet()) {
                //convert key
                Object mapKey = entry.getKey();
                TypeDescriptor keyTypeDescriptor = TypeDescriptor.from(
                        elementTypes == null ? null : elementTypes[0],
                        mapKey);

                Object convertedKey = revertValue(
                        mapKey,
                        keyTypeDescriptor,
                        context
                );

                //convert value
                Object mapValue = entry.getValue();
                TypeDescriptor valueTypeDescriptor = TypeDescriptor.from(
                        elementTypes == null ? null : elementTypes[1],
                        mapValue);

                Object convertedElement = revertValue(
                        mapValue,
                        valueTypeDescriptor,
                        context
                );

                result.put(convertedKey, convertedElement);
            }
            return result;
        }catch (CreationException e){
            handleCreationException(e, context);
            return null;
        }
    }

    private Optional<Object> convertOptional(
            Object value,
            Class<?> optionalType,
            Type elementType,
            DeserializationContext context
    ) throws MappingException {

        TypeDescriptor typeDescriptor = TypeDescriptor.from(elementType, value);
        Object convertedValue = revertValue(
                value,
                typeDescriptor,
                context
        );
        return Optional.ofNullable(convertedValue);
    }

    private Object convertArray(
            Object value,
            Class<?> arrayType,
            DeserializationContext context
    ) throws MappingException {
        Collection<?> source = (Collection<?>) value;
        Class<?> componentType = arrayType.componentType();

        Object result = Array.newInstance(
                componentType,
                source.size()
        );

        int index = 0;

        for (Object component : source) {
            TypeDescriptor typeDescriptor = TypeDescriptor.from(componentType, component);

            Object convertedComponent = revertValue(
                    component,
                    typeDescriptor,
                    context
            );

            Array.set(result, index++, convertedComponent);
        }

        return result;

    }

    private Object convertSimpleValue(Object value, Class<?> targetType) {

        if (value == null) {
            return null;
        }

        if (targetType.isInstance(value)) {
            return value;
        }

        if (targetType == String.class) {
            return value.toString();
        }

        if (targetType == Integer.class || targetType == int.class) {
            return Integer.valueOf(value.toString());
        }

        if (targetType == Long.class || targetType == long.class) {
            return Long.valueOf(value.toString());
        }

        if (targetType == Double.class || targetType == double.class) {
            return Double.valueOf(value.toString());
        }

        if (targetType == Boolean.class || targetType == boolean.class) {
            return Boolean.valueOf(value.toString());
        }

//        if (targetType == BigDecimal.class){
//            return BigDecimal.valueOf(value.toString());
//        }

        throw new IllegalArgumentException(
                "Unsupported conversion to " + targetType.getName()
        );
    }

    private void handleCreationException(CreationException e, DeserializationContext context)
            throws MappingException {
        if(context.getConfig().isIgnoreFailedCreatingFields()){
            System.out.println(e.getMessage());
        }else{
            throw new MappingException("Failed to create target type:", e);
        }
    }


    private void handleMappingException(MappingException e, DeserializationContext context)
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


    <T> Object[] resolveConstructorArguments(Constructor<T> constructor,
                                             Map<Object, Object> inputMap,
                                             DeserializationContext context)
            throws MappingException {
        Parameter[] parameters = constructor.getParameters();
        Object[] args = new Object[parameters.length];

        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            String parameterName = inspector.getParameterName(parameter);

            if(parameterName == null || !inputMap.containsKey(parameterName)) {
                throw new MappingException("Failed to resolve constructor parameter: " + parameterName);
            }

            Object parameterValue = inputMap.get(parameterName);
            TypeDescriptor typeDescriptor = TypeDescriptor.from(
                    parameter.getParameterizedType(),
                    parameterValue);

            args[i] = revertValue(
                    parameterValue,
                    typeDescriptor,
                    context
            );
        }

        return args;
    }
}
