package one.project.mapper;

import one.project.mapper.configuration.MappingConfig;
import one.project.mapper.deserialization.ValueDeserializer;
import one.project.mapper.exception.MappingException;
import one.project.mapper.introspection.ObjectInspector;
import one.project.mapper.serialization.ValueSerializer;

import java.util.Map;

public final class MiniObjectMapper {

    private final MappingConfig mappingConfig = new MappingConfig();

    public MappingConfig getConfigs() {
        return mappingConfig;
    }

    public <T> Map<String, Object> toMap(T inputObject)
            throws MappingException {
        ValueSerializer serializer = new ValueSerializer(new ObjectInspector());
        return serializer.serialize(inputObject, mappingConfig);
    }

    public <T> T toObject(Map<String, Object> inputMap, Class<T> targetType)
            throws MappingException {
        ValueDeserializer deserializer = new ValueDeserializer();
        return deserializer.deserialize(inputMap, targetType, mappingConfig);
    }


}
