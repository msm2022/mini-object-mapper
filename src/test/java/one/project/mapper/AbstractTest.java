package one.project.mapper;

import one.project.mapper.exception.MappingException;

import java.util.Map;

public abstract class AbstractTest {
    Map<Object, Object> doSerialization(Object inputObject) throws MappingException {
        MiniObjectMapper miniMapper = new MiniObjectMapper();
        return miniMapper.toMap(inputObject);
    }

    <T> T doDeserialization(Map<Object, Object> map, Class<T> targetType) throws MappingException {
        MiniObjectMapper miniMapper = new MiniObjectMapper();
        return miniMapper.toObject(map, targetType);
    }

    protected void displayMap(Map<?, ?> result){
        result.forEach((k, v) -> {
            String text = "<%10s,%15s> %10s=%s".formatted(
                    k == null ? "Null": k.getClass().getSimpleName(),
                    v == null ? "Null": v.getClass().getSimpleName(),
                    k, v);
            System.out.println(text);
        });
    }
}
