package one.project.mapper;

import one.project.mapper.configuration.MappingConfig;
import one.project.mapper.configuration.VisibilityLevel;
import one.project.mapper.exception.MappingException;
import one.project.mapper.samples.SampleChild;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MiniObjectMapperTest extends AbstractTest {

    @Test
    void testSerialization() throws MappingException {
         Map<Object, Object> result = generateSampleMap();
         displayMap(result);
        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.size() > 0)
        );
    }

    Map<Object, Object> generateSampleMap() throws MappingException {
        SampleChild sampleClass = new SampleChild(true);
        MiniObjectMapper miniMapper = new MiniObjectMapper();
        MappingConfig mappingConfig = miniMapper.getConfigs();
        mappingConfig.setVisibilityLevel(VisibilityLevel.ANY);
        mappingConfig.setIgnoreTransientFields(true);
        mappingConfig.setIgnoreStaticFields(false);
        return miniMapper.toMap(sampleClass);
    }

    @Test
    void testDeserialization() throws MappingException {
        Map<Object, Object> map = generateSampleMap();

        MiniObjectMapper miniMapper = new MiniObjectMapper();
        MappingConfig mappingConfig = miniMapper.getConfigs();
        mappingConfig.setVisibilityLevel(VisibilityLevel.PROTECTED_AND_PUBLIC);
        mappingConfig.setIgnoreFailedCreatingFields(false);

        Object result = miniMapper.toObject(map, SampleChild.class);
        System.out.println("\nDeserialized Object:");
        System.out.println(result);

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result instanceof SampleChild)
        );
    }


}
