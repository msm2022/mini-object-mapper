package one.project.mapper.deserialization;

import one.project.mapper.annotation.MappingCreator;
import one.project.mapper.annotation.MappingImplementor;
import one.project.mapper.exception.CreationException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.*;

class ObjectCreator {
    <T> T callConstructor(
            Constructor<T> constructor,
            Object[] args) throws CreationException {

        try {
            return constructor.newInstance(args);

        } catch (InvocationTargetException e) {
            throw new CreationException(
                    "Constructor threw an exception for "
                            + constructor.getDeclaringClass().getName(),
                    e.getCause()
            );

        } catch (InstantiationException | IllegalAccessException |
                 IllegalArgumentException e) {

            throw new CreationException(
                    "Failed to instantiate "
                            + constructor.getDeclaringClass().getName()
                            + " using constructor "
                            + constructor.getName(),
                    e
            );
        }
    }

    <T> Constructor<? extends T> getConstructor(Class<T> targetType)
            throws CreationException {

        Class<?> concreteType = findConcreteType(targetType);

        if (isNonStaticInnerClass(concreteType)) {
            throw new CreationException(
                    "Cannot instantiate non-static inner class "
                            + concreteType.getName()
            );
        }

        return (Constructor<? extends T>) findSuitableConstructor(concreteType);
    }

    private <T> Constructor<T> findSuitableConstructor(Class<T> concreteType)
            throws CreationException {

        Constructor<?>[] constructors = concreteType.getDeclaredConstructors();

        List<Constructor<?>> annotatedConstructors =
                Arrays.stream(constructors)
                        .filter(c -> c.isAnnotationPresent(MappingCreator.class))
                        .toList();

        if (annotatedConstructors.size() > 1) {
            throw new CreationException(
                    "Multiple constructors annotated with @MappingCreator: "
                            + concreteType.getName()
            );
        }

        if (annotatedConstructors.size() == 1) {
            return (Constructor<T>) annotatedConstructors.getFirst();
        }

        return Arrays.stream(constructors)
                .filter(c -> c.getParameterCount() == 0)
                .findFirst()
                .map(c -> (Constructor<T>) c)
                .orElseThrow(() -> new CreationException(
                        "No suitable constructor found for "
                                + concreteType.getName()
                ));
    }

    private boolean isNonStaticInnerClass(Class<?> type) {
        return type.isMemberClass()
                && !Modifier.isStatic(type.getModifiers());
    }

    private <T> Class<? extends T> findConcreteType(Class<T> targetType) throws CreationException {
        if (!targetType.isInterface()
                && !Modifier.isAbstract(targetType.getModifiers())) {
            return targetType;
        }

        return findImplementor(targetType);
    }

    private <T> Class<? extends T> findImplementor(
            Class<T> abstractType) throws CreationException {

        MappingImplementor annotation =
                abstractType.getAnnotation(MappingImplementor.class);

        if (annotation == null) {
            throw new CreationException(
                    "No implementation specified for " + abstractType.getName()
            );
        }

        Class<?> implementor = annotation.value();

        if (!abstractType.isAssignableFrom(implementor)
                || implementor.isInterface()
                || Modifier.isAbstract(implementor.getModifiers())) {

            throw new CreationException(
                    "Invalid implementation for " + abstractType.getName()
                            + ": " + implementor.getName()
            );
        }

        return implementor.asSubclass(abstractType);
    }


    Collection<Object> createCollection(Class<?> collectionType)
            throws CreationException {

        if (!Collection.class.isAssignableFrom(collectionType)) {
            throw new CreationException(
                    "Not a Collection type: " + collectionType.getName()
            );
        }

//        if (collectionType.isInterface()
//                && Modifier.isAbstract(collectionType.getModifiers())) {
//            collectionType = findImplementor(collectionType);
//        }

        if (!collectionType.isInterface()
                && !Modifier.isAbstract(collectionType.getModifiers())) {

            return (Collection<Object>) instantiateNoArg(collectionType);
        }


        //List, SequencedCollection, Collection
        return createDefaultCollection(collectionType);
    }

    private Collection<Object> createDefaultCollection(
            Class<?> collectionType) throws CreationException {

        Collection<Object> result;

        if (SortedSet.class.isAssignableFrom(collectionType)) {
            result = new TreeSet<>();

        } else if (Set.class.isAssignableFrom(collectionType)) {
            result = new LinkedHashSet<>();

        } else if (Queue.class.isAssignableFrom(collectionType)) {
            result = new ArrayDeque<>();

        } else {
            //List, SequencedCollection, Collection
            result = new ArrayList<>();
        }

        if (!collectionType.isInstance(result)) {
            throw new CreationException(
                    "No default implementation available for "
                            + collectionType.getName()
            );
        }

        return result;
    }

    Map<Object, Object> createMap(Class<?> mapType)
            throws CreationException {

        if (!Map.class.isAssignableFrom(mapType)) {
            throw new CreationException(
                    "Not a Map type: " + mapType.getName()
            );
        }

//        if (mapType.isInterface()
//                && Modifier.isAbstract(mapType.getModifiers())) {
//            mapType = findImplementor(mapType);
//        }

        if (!mapType.isInterface()
                && !Modifier.isAbstract(mapType.getModifiers())) {

            return (Map<Object, Object>) instantiateNoArg(mapType);
        }

        return createDefaultMap(mapType);
    }

    private Map<Object, Object> createDefaultMap(Class<?> mapType)
            throws CreationException {
        Map<Object, Object> result;
        if (SortedMap.class.isAssignableFrom(mapType)) {
            result = new TreeMap<>();
        } else {
            //AbstractMap, SequencedMap, Map
            result = new LinkedHashMap<>();
        }

        if (!mapType.isInstance(result)) {
            throw new CreationException(
                    "No default implementation available for "
                            + mapType.getName()
            );
        }

        return result;
    }

    private Object instantiateNoArg(Class<?> type)
            throws CreationException {

        try {
            Constructor<?> constructor = type.getDeclaredConstructor();

            if (!constructor.trySetAccessible()) {
                throw new CreationException(
                        "Cannot access constructor of " + type.getName()
                );
            }

            return constructor.newInstance();

        } catch (ReflectiveOperationException | SecurityException | IllegalArgumentException  e) {
            throw new CreationException(
                    "Cannot instantiate " + type.getName(), e
            );
        }
    }
}
