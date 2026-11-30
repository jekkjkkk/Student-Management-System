package com.mycompany.schoolmanagement.model;

import java.util.ArrayList;
import java.util.List;

/** A student with the courses they are enrolled in and the grades they have received. */
public class Student {
    private final String id;
    private String name;
    private final List<Course> courses = new ArrayList<>();
    private final List<Grade> grades = new ArrayList<>();

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Course> getCourses() { return courses; }
    public List<Grade> getGrades() { return grades; }

    @Override
    public String toString() { return id + " - " + name; }
}
