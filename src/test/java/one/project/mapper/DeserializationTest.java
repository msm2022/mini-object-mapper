package one.project.mapper;

import one.project.mapper.exception.MappingException;
import one.project.mapper.samples.SampleChild;
import one.project.mapper.samples.SampleClass;
import one.project.mapper.samples.SerialID;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DeserializationTest extends AbstractTest{

    @Test
    void testGenericClassDeserialization() throws MappingException {
        SampleChild sample = new SampleChild(true);
        Map<Object, Object> mapResult = doSerialization(sample);
        SampleChild result = doDeserialization(mapResult, SampleChild.class);

        assertAll(
                () -> assertNotNull(result),
                () -> assertNotNull(result.getSerialID()),
                () -> assertTrue(result.getSerialID() instanceof SerialID<String>),
                () -> assertTrue(result.getSerialID().getSeries() instanceof String)
        );
    }


}
