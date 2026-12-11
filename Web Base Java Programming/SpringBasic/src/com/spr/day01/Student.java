package com.spr.day01;

import java.util.List;


public class Student {
    private String name;
    private String city;
    private int marks;
    private List<String> Subjects;
    private Address address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getMarks() {
        return marks;
    }

    public void setMarks(int marks) {
        this.marks = marks;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public List<String> getSubjects() {
        return Subjects;
    }

    public void setSubjects(List<String> Subjects) {
        this.Subjects = Subjects;
    }

    

    @Override
    public String toString() {
        return "Student{" + "name=" + name + ", city=" + city + ", marks=" + marks + ", Subjects=" + Subjects + ", address=" + address + '}';
    }           
}