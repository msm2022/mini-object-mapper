package one.project.mapper.samples;

import one.project.mapper.annotation.MappingProperty;
import one.project.mapper.annotation.MappingVisibility;
import one.project.mapper.configuration.VisibilityLevel;
import one.project.mapper.annotation.MappingCreator;

import java.util.*;

@MappingVisibility(VisibilityLevel.ANY)
public class SampleClass {

    String name;
    @MappingProperty
    public Date birthDate;
    private WeekDays birthday;
    static String[] className;
    protected List<ArrayList<String>> nickName;
    public Map<List, Map<String, Address>> adresses;
    @MappingProperty
    protected SerialID<String> serialID;
    protected List<?> wildCard;

    public SampleClass(){

    }

    public SampleClass(boolean fillObject){
        if(fillObject) {
            name = "Sarah";
            birthDate = new Date();
            String className = "A52";
            birthday = WeekDays.FRIDAY;
            nickName = List.of((new ArrayList<>(Arrays.asList("Buenos Aires", "Córdoba", "La Plata"))));
            adresses = Map.of(new ArrayList(), Map.of("Address1", new Address("Tehran", "Iran"),
                    "Address2", new Address("Berlin", "Germany")));
            serialID = new SerialID("DR19548");
            wildCard = new LinkedList<>();
        }
    }

    @MappingVisibility(VisibilityLevel.ANY)
    public static class Address {
        private String city;
        private String country;

        @MappingCreator
        public Address(String city, String country) {
            this.city = city;
            this.country = country;
        }

        @Override
        public String toString() {
            return "Address{" +
                    "city='" + city + '\'' +
                    ", country='" + country + '\'' +
                    '}';
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public WeekDays getBirthday() {
        return birthday;
    }

    public void setBirthday(WeekDays birthday) {
        this.birthday = birthday;
    }

    public static String[] getClassName() {
        return className;
    }

    public static void setClassName(String[] className) {
        SampleClass.className = className;
    }

    public List<ArrayList<String>> getNickName() {
        return nickName;
    }

    public void setNickName(List<ArrayList<String>> nickName) {
        this.nickName = nickName;
    }

    public Map<List, Map<String, Address>> getAdresses() {
        return adresses;
    }

    public void setAdresses(Map<List, Map<String, Address>> adresses) {
        this.adresses = adresses;
    }

    public SerialID<String> getSerialID() {
        return serialID;
    }

    public void setSerialID(SerialID<String> serialID) {
        this.serialID = serialID;
    }

    public List<?> getWildCard() {
        return wildCard;
    }

    public void setWildCard(List<?> wildCard) {
        this.wildCard = wildCard;
    }
}




