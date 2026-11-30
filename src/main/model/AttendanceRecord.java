package com.mycompany.schoolmanagement.model;

import java.time.LocalDate;

/** One attendance entry: a student's status in a course on a given day. */
public class AttendanceRecord {
    public enum Status { PRESENT, LATE, ABSENT }

    private final String studentId;
    private final String courseId;
    private final LocalDate date;
    private Status status;

    public AttendanceRecord(String studentId, String courseId, LocalDate date, Status status) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.date = date;
        this.status = status;
    }

    public String getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public LocalDate getDate() { return date; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
