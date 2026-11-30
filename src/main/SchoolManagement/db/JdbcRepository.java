package com.mycompany.schoolmanagement.db;

import com.mycompany.schoolmanagement.exception.DataAccessException;
import com.mycompany.schoolmanagement.exception.DuplicateException;
import com.mycompany.schoolmanagement.exception.SmsException;
import com.mycompany.schoolmanagement.model.AttendanceRecord;
import com.mycompany.schoolmanagement.model.Course;
import com.mycompany.schoolmanagement.model.Grade;
import com.mycompany.schoolmanagement.model.Student;
import com.mycompany.schoolmanagement.util.PasswordUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** MySQL implementation using plain JDBC and prepared statements. */
public class JdbcRepository implements Repository {

    private interface SqlAction<T> {
        T run(Connection c) throws SQLException;
    }

    private <T> T exec(SqlAction<T> action) throws DataAccessException {
        try (Connection c = DBConnection.get()) {
            return action.run(c);
        } catch (SQLException e) {
            throw new DataAccessException("Database error: " + e.getMessage(), e);
        }
    }

    // ---------- students ----------
    @Override
    public List<Student> loadStudents() throws SmsException {
        return exec(c -> {
            List<Student> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT id, name FROM students ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new Student(rs.getString("id"), rs.getString("name")));
            }
            return out;
        });
    }

    @Override
    public void insertStudent(Student s) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO students(id, name) VALUES (?, ?)")) {
                ps.setString(1, s.getId());
                ps.setString(2, s.getName());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void updateStudent(Student s) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE students SET name = ? WHERE id = ?")) {
                ps.setString(1, s.getName());
                ps.setString(2, s.getId());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void deleteStudent(String id) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            }
            return null;
        });
    }

    // ---------- courses ----------
    @Override
    public List<Course> loadCourses() throws SmsException {
        return exec(c -> {
            List<Course> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT course_id, course_name FROM courses ORDER BY course_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new Course(rs.getString("course_id"), rs.getString("course_name")));
            }
            return out;
        });
    }

    @Override
    public void insertCourse(Course course) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO courses(course_id, course_name) VALUES (?, ?)")) {
                ps.setString(1, course.getCourseId());
                ps.setString(2, course.getCourseName());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void updateCourse(Course course) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE courses SET course_name = ? WHERE course_id = ?")) {
                ps.setString(1, course.getCourseName());
                ps.setString(2, course.getCourseId());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void deleteCourse(String courseId) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE course_id = ?")) {
                ps.setString(1, courseId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    // ---------- enrollments ----------
    @Override
    public List<String[]> loadEnrollments() throws SmsException {
        return exec(c -> {
            List<String[]> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT student_id, course_id FROM enrollments");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new String[]{rs.getString(1), rs.getString(2)});
            }
            return out;
        });
    }

    @Override
    public void addEnrollment(String studentId, String courseId) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO enrollments(student_id, course_id) VALUES (?, ?)")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void removeEnrollment(String studentId, String courseId) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM enrollments WHERE student_id = ? AND course_id = ?")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    // ---------- grades ----------
    @Override
    public List<Grade> loadGrades() throws SmsException {
        return exec(c -> {
            List<Grade> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT student_id, course_id, score FROM grades");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new Grade(rs.getString(1), rs.getString(2), rs.getDouble(3)));
            }
            return out;
        });
    }

    @Override
    public void saveGrade(Grade g) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO grades(student_id, course_id, score) VALUES (?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE score = VALUES(score)")) {
                ps.setString(1, g.getStudentId());
                ps.setString(2, g.getCourseId());
                ps.setDouble(3, g.getScore());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void deleteGrade(String studentId, String courseId) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM grades WHERE student_id = ? AND course_id = ?")) {
                ps.setString(1, studentId);
                ps.setString(2, courseId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    // ---------- attendance ----------
    @Override
    public List<AttendanceRecord> loadAttendance() throws SmsException {
        return exec(c -> {
            List<AttendanceRecord> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT student_id, course_id, att_date, status FROM attendance");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new AttendanceRecord(rs.getString(1), rs.getString(2),
                            rs.getDate(3).toLocalDate(), AttendanceRecord.Status.valueOf(rs.getString(4))));
                }
            }
            return out;
        });
    }

    @Override
    public void saveAttendance(AttendanceRecord r) throws SmsException {
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO attendance(student_id, course_id, att_date, status) VALUES (?, ?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE status = VALUES(status)")) {
                ps.setString(1, r.getStudentId());
                ps.setString(2, r.getCourseId());
                ps.setDate(3, Date.valueOf(r.getDate()));
                ps.setString(4, r.getStatus().name());
                ps.executeUpdate();
            }
            return null;
        });
    }

    // ---------- users ----------
    @Override
    public boolean authenticate(String username, String password) throws SmsException {
        return exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT salt, password_hash FROM users WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getString(2).equals(PasswordUtil.hash(rs.getString(1), password));
                }
            }
        });
    }

    @Override
    public void registerUser(String fullName, String username, String password) throws SmsException {
        boolean exists = exec(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
        if (exists) throw new DuplicateException("Username '" + username + "' is already taken.");
        String salt = PasswordUtil.newSalt();
        exec(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users(username, full_name, salt, password_hash) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, fullName);
                ps.setString(3, salt);
                ps.setString(4, PasswordUtil.hash(salt, password));
                ps.executeUpdate();
            }
            return null;
        });
    }
}
