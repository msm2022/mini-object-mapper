package one.project.mapper;

import one.project.mapper.exception.MappingException;
import one.project.mapper.samples.SampleChild;
import one.project.mapper.samples.SampleClass;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SerializationTest extends AbstractTest{

    @Test
    void testNestedCollections() throws MappingException {
        SampleChild sample = new SampleChild();

        List sampleList = new ArrayList<>();
        sample.setAdresses(Map.of(sampleList,
                Map.of("Address1", new SampleClass.Address("Tehran", "Iran"),
                "Address2", new SampleClass.Address("Berlin", "Germany"))));

        Map<Object, Object> result = doSerialization(sample);
        Map<List, Map<String, Map<String, Object>>> adresses =
                ( Map<List, Map<String, Map<String, Object>>>) result.get("adresses");
        Map<String, Map<String, Object>> firstElement = adresses.get(sampleList);
        Map<String, Object> address1 = firstElement.get("Address1");

        assertAll(
                () -> assertFalse(result.keySet().isEmpty()),
                () -> assertTrue(firstElement.containsKey("Address1")),
                () -> assertNotNull(firstElement.get("Address1")),
                () -> assertEquals("Tehran", address1.get("city"))
        );
    }


}
