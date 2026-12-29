package one.project.mapper.samples;

import one.project.mapper.annotation.IgnoreMapping;
import one.project.mapper.annotation.MappingProperty;
import one.project.mapper.annotation.MappingVisibility;
import one.project.mapper.configuration.VisibilityLevel;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@MappingVisibility(VisibilityLevel.ANY)
public class SampleChild extends SampleClass {
    private  Integer age;
    @IgnoreMapping
    String name = "child";
    @MappingProperty(name = "   GPA  ")
    private transient double gpa;
    public Set skills;
    Optional<String[][]> siblings;
    @IgnoreMapping
    protected Optional diplomas;

    public SampleChild(){
        super();
    }
    public SampleChild(boolean fillObject){
        super(fillObject);
        if(fillObject) {
            age = 15;
            gpa = 17.5;
            skills = new HashSet<>(Arrays.asList("Java", "SQL"));
            siblings = Optional.of(new String[][]{{"Mahsa", "Ahmad"},{"Ali"}});
            diplomas = Optional.of("Master");
        }
    }

    @Override
    public String toString() {
        return "ChildSampleClass{" + "\n" +
                "age=" + age + "\n" +
                ", gpa=" + gpa + "\n" +
                ", skills=" + skills + "\n" +
                ", siblings=" + (siblings== null? null: Arrays.deepToString(siblings.orElse(null))) + "\n" +
                ", name='" + name + '\'' + "\n" +
                ", super.name='" + super.name + '\'' + "\n" +
                ", birthDate='" + birthDate + '\'' + "\n" +
                ", nickName='" + nickName + '\'' + "\n" +
                ", adresses=" + (adresses == null? "null": adresses.toString()) + "\n" +
                ", diplomas=" + (diplomas == null ? "null": diplomas.orElse(null)) + "\n" +
                ", serialID=" + (serialID == null? "null": serialID.toString()) + "\n" +
                ", unknown=" + (wildCard == null? "null": wildCard.toString()) + "\n" +
                '}';
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    public Set getSkills() {
        return skills;
    }

    public void setSkills(Set skills) {
        this.skills = skills;
    }

    public Optional<String[][]> getSiblings() {
        return siblings;
    }

    public void setSiblings(Optional<String[][]> siblings) {
        this.siblings = siblings;
    }

    public Optional getDiplomas() {
        return diplomas;
    }

    public void setDiplomas(Optional diplomas) {
        this.diplomas = diplomas;
    }
}
