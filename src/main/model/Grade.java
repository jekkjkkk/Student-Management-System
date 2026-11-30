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


    public double getCollegeGrade() { return toCollegeGrade(score); }


    public String getLetter() { return String.format("%.2f", getCollegeGrade()); }

    public boolean isPassing() { return getCollegeGrade() <= 3.00; }

    public static double toCollegeGrade(double s) {
        if (s >= 97) return 1.00;
        if (s >= 94) return 1.25;
        if (s >= 91) return 1.50;
        if (s >= 88) return 1.75;
        if (s >= 85) return 2.00;
        if (s >= 82) return 2.25;
        if (s >= 79) return 2.50;
        if (s >= 76) return 2.75;
        if (s >= 75) return 3.00;
        return 5.00; // failed
    }

    public static String letter(double s) {
        return String.format("%.2f", toCollegeGrade(s));
    }

    @Override
    public String toString() {
        return studentId + "/" + courseId + ": " + score + " (" + getLetter() + ")";
    }
}
