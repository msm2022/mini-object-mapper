package one.project.mapper.samples;

import one.project.mapper.annotation.MappingCreator;
import one.project.mapper.annotation.MappingProperty;
import one.project.mapper.annotation.MappingVisibility;
import one.project.mapper.configuration.VisibilityLevel;

@MappingVisibility(VisibilityLevel.ANY)
public class SerialID<T>{
    private int serialNumber = 1144654;
    @MappingProperty
    private T series ;

    @MappingCreator
    public SerialID(@MappingProperty(name="series") T idType){
        series = idType;
    }

    @Override
    public String toString() {
        return "SerialID{" +
                "serialNumber=" + serialNumber +
                ", series='" + series + '\'' +
                '}';
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(int serialNumber) {
        this.serialNumber = serialNumber;
    }

    public T getSeries() {
        return series;
    }

    public void setSeries(T series) {
        this.series = series;
    }

}
