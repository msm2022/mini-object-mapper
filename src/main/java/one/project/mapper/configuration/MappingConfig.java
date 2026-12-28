package one.project.mapper.configuration;

public class MappingConfig {
    private VisibilityLevel visibilityLevel =  VisibilityLevel.DEFAULT;
    private boolean ignoreStaticFields = true;
    private boolean ignoreTransientFields = true;
    private boolean ignoreSyntheticFields = true;
    private boolean ignoreFailedMappingFields = true;
    private boolean ignoreFailedCreatingFields = true;

    public void setVisibilityLevel(VisibilityLevel visibilityLevel) {
        this.visibilityLevel = visibilityLevel;
    }

    public VisibilityLevel getVisibilityLevel(){
        return visibilityLevel;
    }

    public boolean isIgnoreStaticFields() {
        return ignoreStaticFields;
    }

    public void setIgnoreStaticFields(boolean ignoreStaticFields) {
        this.ignoreStaticFields = ignoreStaticFields;
    }

    public boolean isIgnoreTransientFields() {
        return ignoreTransientFields;
    }

    public void setIgnoreTransientFields(boolean ignoreTransientFields) {
        this.ignoreTransientFields = ignoreTransientFields;
    }

    public boolean isIgnoreSyntheticFields() {
        return ignoreSyntheticFields;
    }

    public void setIgnoreSyntheticFields(boolean ignoreSyntheticFields) {
        this.ignoreSyntheticFields = ignoreSyntheticFields;
    }

    public boolean isIgnoreFailedMappingFields() {
        return ignoreFailedMappingFields;
    }

    public void setIgnoreFailedMappingFields(boolean ignoreFailedMappingFields) {
        this.ignoreFailedMappingFields = ignoreFailedMappingFields;
    }

    public boolean isIgnoreFailedCreatingFields() {
        return ignoreFailedCreatingFields;
    }

    public void setIgnoreFailedCreatingFields(boolean ignoreFailedCreatingFields) {
        this.ignoreFailedCreatingFields = ignoreFailedCreatingFields;
    }
}
