package one.project.mapper.deserialization;

import one.project.mapper.configuration.MappingConfig;

import java.util.Objects;

public class DeserializationContext {
    private final MappingConfig config;

    DeserializationContext(MappingConfig config) {
        this.config = Objects.requireNonNull(config, "MappingConfig cannot be null");
    }

    MappingConfig getConfig() {
        return config;
    }
}
