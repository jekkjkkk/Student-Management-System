package com.mycompany.schoolmanagement.model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private final String courseId;
    private String courseName;
    private final List<Student> enrolledStudents = new ArrayList<>();

    public Course(String courseId, String courseName) {
        this.courseId = courseId;
        this.courseName = courseName;
    }

    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public List<Student> getEnrolledStudents() { return enrolledStudents; }

    @Override
    public String toString() { return courseId + " - " + courseName; }
}
