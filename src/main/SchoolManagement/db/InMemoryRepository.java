package com.mycompany.schoolmanagement.db;

import com.mycompany.schoolmanagement.exception.DuplicateException;
import com.mycompany.schoolmanagement.exception.SmsException;
import com.mycompany.schoolmanagement.model.AttendanceRecord;
import com.mycompany.schoolmanagement.model.Course;
import com.mycompany.schoolmanagement.model.Grade;
import com.mycompany.schoolmanagement.model.Student;
import com.mycompany.schoolmanagement.util.PasswordUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Non-persistent repository for demo mode (no MySQL) and for tests. */
public class InMemoryRepository implements Repository {
    private final List<Student> students = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<String[]> enrollments = new ArrayList<>();
    private final List<Grade> grades = new ArrayList<>();
    private final List<AttendanceRecord> attendance = new ArrayList<>();
    private final Map<String, String[]> users = new HashMap<>();

    @Override public List<Student> loadStudents() {
        List<Student> out = new ArrayList<>();
        for (Student s : students) out.add(new Student(s.getId(), s.getName()));
        return out;
    }
    @Override public void insertStudent(Student s) { students.add(new Student(s.getId(), s.getName())); }
    @Override public void updateStudent(Student s) {
        for (Student x : students) if (x.getId().equals(s.getId())) x.setName(s.getName());
    }
    @Override public void deleteStudent(String id) {
        students.removeIf(s -> s.getId().equals(id));
        enrollments.removeIf(e -> e[0].equals(id));
        grades.removeIf(g -> g.getStudentId().equals(id));
        attendance.removeIf(a -> a.getStudentId().equals(id));
    }

    @Override public List<Course> loadCourses() {
        List<Course> out = new ArrayList<>();
        for (Course c : courses) out.add(new Course(c.getCourseId(), c.getCourseName()));
        return out;
    }
    @Override public void insertCourse(Course c) { courses.add(new Course(c.getCourseId(), c.getCourseName())); }
    @Override public void updateCourse(Course c) {
        for (Course x : courses) if (x.getCourseId().equals(c.getCourseId())) x.setCourseName(c.getCourseName());
    }
    @Override public void deleteCourse(String id) {
        courses.removeIf(c -> c.getCourseId().equals(id));
        enrollments.removeIf(e -> e[1].equals(id));
        grades.removeIf(g -> g.getCourseId().equals(id));
        attendance.removeIf(a -> a.getCourseId().equals(id));
    }

    @Override public List<String[]> loadEnrollments() { return new ArrayList<>(enrollments); }
    @Override public void addEnrollment(String sid, String cid) { enrollments.add(new String[]{sid, cid}); }
    @Override public void removeEnrollment(String sid, String cid) {
        enrollments.removeIf(e -> e[0].equals(sid) && e[1].equals(cid));
    }

    @Override public List<Grade> loadGrades() {
        List<Grade> out = new ArrayList<>();
        for (Grade g : grades) out.add(new Grade(g.getStudentId(), g.getCourseId(), g.getScore()));
        return out;
    }
    @Override public void saveGrade(Grade g) {
        deleteGrade(g.getStudentId(), g.getCourseId());
        grades.add(new Grade(g.getStudentId(), g.getCourseId(), g.getScore()));
    }
    @Override public void deleteGrade(String sid, String cid) {
        grades.removeIf(g -> g.getStudentId().equals(sid) && g.getCourseId().equals(cid));
    }

    @Override public List<AttendanceRecord> loadAttendance() {
        List<AttendanceRecord> out = new ArrayList<>();
        for (AttendanceRecord a : attendance) {
            out.add(new AttendanceRecord(a.getStudentId(), a.getCourseId(), a.getDate(), a.getStatus()));
        }
        return out;
    }
    @Override public void saveAttendance(AttendanceRecord r) {
        attendance.removeIf(a -> a.getStudentId().equals(r.getStudentId())
                && a.getCourseId().equals(r.getCourseId()) && a.getDate().equals(r.getDate()));
        attendance.add(new AttendanceRecord(r.getStudentId(), r.getCourseId(), r.getDate(), r.getStatus()));
    }

    @Override public boolean authenticate(String username, String password) {
        String[] rec = users.get(username);
        return rec != null && rec[1].equals(PasswordUtil.hash(rec[0], password));
    }
    @Override public void registerUser(String fullName, String username, String password) throws SmsException {
        if (users.containsKey(username)) throw new DuplicateException("Username '" + username + "' is already taken.");
        String salt = PasswordUtil.newSalt();
        users.put(username, new String[]{salt, PasswordUtil.hash(salt, password)});
    }
}
