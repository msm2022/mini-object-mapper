package one.project.mapper;

import one.project.mapper.configuration.CustomConverter;
import one.project.mapper.configuration.MappingConfig;
import one.project.mapper.configuration.VisibilityLevel;
import one.project.mapper.exception.MappingException;
import one.project.mapper.samples.SampleChild;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CustomConverterTest {
    @Test
    void testCustomConverterSerialization() throws MappingException {
        Map<Object, Object> mapResult = serializeWithConverter();
        assertAll(
                () -> assertTrue(mapResult.containsKey("birthDate")),
                () -> assertNotNull(mapResult.get("birthDate")),
                () -> assertTrue(mapResult.get("birthDate") instanceof String)
        );
    }

    @Test
    void testCustomConverterDeserialization() throws MappingException {
        Map<Object, Object> mapResult = serializeWithConverter();

        MiniObjectMapper miniMapper = new MiniObjectMapper();
        MappingConfig mappingConfig = miniMapper.getConfigs();
        mappingConfig.setVisibilityLevel(VisibilityLevel.PROTECTED_AND_PUBLIC);
        mappingConfig.setIgnoreFailedCreatingFields(false);
        mappingConfig.registerConverter(Date.class, declareDeserializer());

        Object result = miniMapper.toObject(mapResult, SampleChild.class);
        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result instanceof SampleChild),
                () -> assertNotNull(((SampleChild)result).birthDate),
                () -> assertTrue(((SampleChild)result).birthDate instanceof Date)
        );
    }

    private CustomConverter declareSerializer(){
        return new CustomConverter() {

            @Override
            public Object convert(Object value) {
//                throw new RuntimeException();
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value);
            }
        };
    }

    private CustomConverter declareDeserializer(){
        return new CustomConverter() {

            @Override
            public Object convert(Object value) throws ParseException {
//                throw new RuntimeException();
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .parse((String) value);
            }
        };
    }

    Map<Object, Object> serializeWithConverter() throws MappingException {
        SampleChild sampleClass = new SampleChild(true);
        MiniObjectMapper miniMapper = new MiniObjectMapper();
        MappingConfig mappingConfig = miniMapper.getConfigs();
        mappingConfig.setVisibilityLevel(VisibilityLevel.DEFAULT);
        mappingConfig.setIgnoreTransientFields(true);
        mappingConfig.setIgnoreStaticFields(true);
        mappingConfig.registerConverter(java.util.Date.class, declareSerializer());
        return miniMapper.toMap(sampleClass);
    }
}
