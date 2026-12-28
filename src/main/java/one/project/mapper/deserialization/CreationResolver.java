package one.project.mapper.deserialization;

import one.project.mapper.exception.CreationException;
import one.project.mapper.exception.MappingException;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Map;

class CreationResolver {
    private final ObjectCreator creator;

    CreationResolver(ObjectCreator creator) {
        this.creator = creator;
    }

    public <T> T instantiateObject(
            Class<T> targetType,
            ArgumentResolver resolver)
            throws CreationException, MappingException {

        Constructor<? extends T> constructor =
                creator.getConstructor(targetType);

        if (!constructor.trySetAccessible()) {
            throw new CreationException(
                    "Cannot access constructor of " + targetType.getName()
            );
        }

        Object[] args = resolver.resolveConstructorArguments(constructor);

        return creator.callConstructor(constructor, args);
    }

    public Collection<Object> createCollection(Class<?> collectionType)
            throws CreationException {
        return creator.createCollection(collectionType);
    }

    public Map<Object, Object> createMap(Class<?> mapType)
            throws CreationException {
        return creator.createMap(mapType);
    }
}
