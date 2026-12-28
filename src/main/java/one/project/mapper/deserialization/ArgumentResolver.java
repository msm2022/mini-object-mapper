package one.project.mapper.deserialization;

import one.project.mapper.exception.MappingException;

import java.lang.reflect.Constructor;
import java.util.Map;

@FunctionalInterface
interface ArgumentResolver {
    Object[] resolveConstructorArguments(Constructor<?> constructor)
            throws MappingException;

}
