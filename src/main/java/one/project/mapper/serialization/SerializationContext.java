package one.project.mapper.serialization;

import one.project.mapper.configuration.MappingConfig;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;

class SerializationContext {
    private final MappingConfig config;

    private final Set<Object> activeObjects =
            Collections.newSetFromMap(new IdentityHashMap<>());

    SerializationContext(MappingConfig config) {
        this.config = Objects.requireNonNull(config, "MappingConfig cannot be null");
    }

    MappingConfig getConfig() {
        return config;
    }

    /**
     * Registers an object as currently being serialized.
     *
     * @param object the object to register
     * @return true if the object was not already being serialized;
     *         false if it was already active
     */
    boolean enter(Object object) {
        return activeObjects.add(object);
    }

    /**
     * Removes an object from the active serialization path.
     *
     * @param object the object to remove
     */
    void exit(Object object) {
        activeObjects.remove(object);
    }
}
