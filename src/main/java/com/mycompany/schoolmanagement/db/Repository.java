package com.mycompany.schoolmanagement.db;

import com.mycompany.schoolmanagement.exception.SmsException;
import com.mycompany.schoolmanagement.model.AttendanceRecord;
import com.mycompany.schoolmanagement.model.Course;
import com.mycompany.schoolmanagement.model.Grade;
import com.mycompany.schoolmanagement.model.Student;

import java.util.List;

public interface Repository {
    List<Student> loadStudents() throws SmsException;
    void insertStudent(Student s) throws SmsException;
    void updateStudent(Student s) throws SmsException;
    void deleteStudent(String id) throws SmsException;

    List<Course> loadCourses() throws SmsException;
    void insertCourse(Course c) throws SmsException;
    void updateCourse(Course c) throws SmsException;
    void deleteCourse(String courseId) throws SmsException;

    List<String[]> loadEnrollments() throws SmsException;
    void addEnrollment(String studentId, String courseId) throws SmsException;
    void removeEnrollment(String studentId, String courseId) throws SmsException;

    List<Grade> loadGrades() throws SmsException;
    void saveGrade(Grade g) throws SmsException;
    void deleteGrade(String studentId, String courseId) throws SmsException;

    List<AttendanceRecord> loadAttendance() throws SmsException;
    void saveAttendance(AttendanceRecord r) throws SmsException;

    boolean authenticate(String username, String password) throws SmsException;
    void registerUser(String fullName, String username, String password) throws SmsException;
}
