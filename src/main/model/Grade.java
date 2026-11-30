package com.mycompany.schoolmanagement.model;
public class Grade {
    private final String studentId;
    private final String courseId;
    private double score;

    public Grade(String studentId, String courseId, double score) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
    }

    public String getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public String getLetter() { return letter(score); }

    public static String letter(double s) {
        if (s >= 90) return "A";
        if (s >= 80) return "B";
        if (s >= 70) return "C";
        if (s >= 60) return "D";
        return "F";
    }

    @Override
    public String toString() { return studentId + "/" + courseId + ": " + score; }
}
