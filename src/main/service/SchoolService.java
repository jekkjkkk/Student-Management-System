package com.mycompany.schoolmanagement.service;

import com.mycompany.schoolmanagement.db.Repository;
import com.mycompany.schoolmanagement.exception.DuplicateException;
import com.mycompany.schoolmanagement.exception.NotFoundException;
import com.mycompany.schoolmanagement.exception.SmsException;
import com.mycompany.schoolmanagement.exception.ValidationException;
import com.mycompany.schoolmanagement.model.AttendanceRecord;
import com.mycompany.schoolmanagement.model.Course;
import com.mycompany.schoolmanagement.model.Grade;
import com.mycompany.schoolmanagement.model.Student;
import com.mycompany.schoolmanagement.util.GradeSearch;
import com.mycompany.schoolmanagement.util.MergeSort;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public class SchoolService {
    public static final double PASSING_AVERAGE = 75.0;

    private static final Pattern ID_PATTERN = Pattern.compile("[A-Z0-9._-]{1,20}");

    private final Repository repo;
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<Grade> grades = new ArrayList<>();
    private final ArrayList<AttendanceRecord> attendance = new ArrayList<>();

    public SchoolService(Repository repo) throws SmsException {
        this.repo = repo;
        load();
    }

    public void reload() throws SmsException {
        load();
    }

    private void load() throws SmsException {
        students.clear();
        courses.clear();
        grades.clear();
        attendance.clear();
        students.addAll(repo.loadStudents());
        courses.addAll(repo.loadCourses());
        for (String[] e : repo.loadEnrollments()) {
            Student s = findStudent(e[0]);
            Course c = findCourse(e[1]);
            if (s != null && c != null) link(s, c);
        }
        grades.addAll(repo.loadGrades());
        MergeSort.sort(grades, GradeSearch.KEY_ORDER);
        for (Grade g : grades) {
            Student s = findStudent(g.getStudentId());
            if (s != null) s.getGrades().add(g);
        }
        attendance.addAll(repo.loadAttendance());
    }
    public Student addStudent(String id, String name) throws SmsException {
        String sid = validId(id, "Student ID");
        String n = requireText(name, "Student name");
        if (findStudent(sid) != null) throw new DuplicateException("A student with ID " + sid + " already exists.");
        Student s = new Student(sid, n);
        repo.insertStudent(s);
        students.add(s);
        return s;
    }

    public void updateStudent(String id, String newName) throws SmsException {
        Student s = requireStudent(id);
        String n = requireText(newName, "Student name");
        repo.updateStudent(new Student(s.getId(), n));
        s.setName(n);
    }

    public void deleteStudent(String id) throws SmsException {
        Student s = requireStudent(id);
        repo.deleteStudent(s.getId());
        for (Course c : s.getCourses()) c.getEnrolledStudents().remove(s);
        grades.removeIf(g -> g.getStudentId().equals(s.getId()));
        attendance.removeIf(a -> a.getStudentId().equals(s.getId()));
        students.remove(s);
    }
    public List<Student> searchStudents(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Student> out = new ArrayList<>();
        for (Student s : students) {
            if (q.isEmpty() || s.getId().toLowerCase().contains(q) || s.getName().toLowerCase().contains(q)) out.add(s);
        }
        MergeSort.sort(out, BY_STUDENT_NAME);
        return out;
    }

    public List<Student> getStudentsSortedByName() {
        List<Student> copy = new ArrayList<>(students);
        MergeSort.sort(copy, BY_STUDENT_NAME);
        return copy;
    }

    public Student findStudent(String id) {
        String key = norm(id);
        if (key == null) return null;
        for (Student s : students) if (s.getId().equals(key)) return s;
        return null;
    }

    public Student requireStudent(String id) throws NotFoundException {
        Student s = findStudent(id);
        if (s == null) throw new NotFoundException("No student found with ID " + (id == null ? "" : id.trim()) + ".");
        return s;
    }
    public Course addCourse(String courseId, String courseName) throws SmsException {
        String id = validId(courseId, "Course ID");
        String name = requireText(courseName, "Course name");
        if (findCourse(id) != null) throw new DuplicateException("A course with ID " + id + " already exists.");
        Course c = new Course(id, name);
        repo.insertCourse(c);
        courses.add(c);
        return c;
    }

    public void updateCourse(String courseId, String newName) throws SmsException {
        Course c = requireCourse(courseId);
        String n = requireText(newName, "Course name");
        repo.updateCourse(new Course(c.getCourseId(), n));
        c.setCourseName(n);
    }

    public void deleteCourse(String courseId) throws SmsException {
        Course c = requireCourse(courseId);
        repo.deleteCourse(c.getCourseId());
        for (Student s : c.getEnrolledStudents()) {
            s.getCourses().remove(c);
            s.getGrades().removeIf(g -> g.getCourseId().equals(c.getCourseId()));
        }
        grades.removeIf(g -> g.getCourseId().equals(c.getCourseId()));
        attendance.removeIf(a -> a.getCourseId().equals(c.getCourseId()));
        courses.remove(c);
    }
    public List<Course> searchCourses(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Course> out = new ArrayList<>();
        for (Course c : courses) {
            if (q.isEmpty() || c.getCourseId().toLowerCase().contains(q) || c.getCourseName().toLowerCase().contains(q)) out.add(c);
        }
        MergeSort.sort(out, BY_COURSE_NAME);
        return out;
    }

    public List<Course> getCoursesSortedByName() {
        List<Course> copy = new ArrayList<>(courses);
        MergeSort.sort(copy, BY_COURSE_NAME);
        return copy;
    }

    public Course findCourse(String courseId) {
        String key = norm(courseId);
        if (key == null) return null;
        for (Course c : courses) if (c.getCourseId().equals(key)) return c;
        return null;
    }

    public Course requireCourse(String courseId) throws NotFoundException {
        Course c = findCourse(courseId);
        if (c == null) throw new NotFoundException("No course found with ID " + (courseId == null ? "" : courseId.trim()) + ".");
        return c;
    }
    public void enroll(String studentId, String courseId) throws SmsException {
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseId);
        if (c.getEnrolledStudents().contains(s)) {
            throw new DuplicateException(s.getName() + " is already enrolled in " + c.getCourseId() + ".");
        }
        repo.addEnrollment(s.getId(), c.getCourseId());
        link(s, c);
    }

    public void unenroll(String studentId, String courseId) throws SmsException {
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseId);
        if (!c.getEnrolledStudents().contains(s)) {
            throw new NotFoundException(s.getName() + " is not enrolled in " + c.getCourseId() + ".");
        }
        repo.removeEnrollment(s.getId(), c.getCourseId());
        repo.deleteGrade(s.getId(), c.getCourseId());
        removeGradeFromMemory(s.getId(), c.getCourseId());
        s.getCourses().remove(c);
        c.getEnrolledStudents().remove(s);
    }

    public boolean isEnrolled(String studentId, String courseId) {
        Student s = findStudent(studentId);
        Course c = findCourse(courseId);
        return s != null && c != null && c.getEnrolledStudents().contains(s);
    }

    public List<Course> getEnrolledCourses(String studentId) {
        Student s = findStudent(studentId);
        List<Course> out = new ArrayList<>();
        if (s != null) out.addAll(s.getCourses());
        MergeSort.sort(out, Comparator.comparing(Course::getCourseId));
        return out;
    }

    public List<Student> getEnrolledStudents(String courseId) {
        Course c = findCourse(courseId);
        List<Student> out = new ArrayList<>();
        if (c != null) out.addAll(c.getEnrolledStudents());
        MergeSort.sort(out, BY_STUDENT_NAME);
        return out;
    }
    public Grade setGrade(String studentId, String courseId, double score) throws SmsException {
        if (Double.isNaN(score) || score < 0 || score > 100) {
            throw new ValidationException("Score must be between 0 and 100.");
        }
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseId);
        if (!c.getEnrolledStudents().contains(s)) {
            throw new ValidationException(s.getName() + " is not enrolled in " + c.getCourseId() + ".");
        }
        repo.saveGrade(new Grade(s.getId(), c.getCourseId(), score));
        int idx = GradeSearch.binarySearch(grades, s.getId(), c.getCourseId());
        if (idx >= 0) {
            Grade g = grades.get(idx);
            g.setScore(score);
            return g;
        }
        Grade g = new Grade(s.getId(), c.getCourseId(), score);
        grades.add(-(idx + 1), g);
        s.getGrades().add(g);
        return g;
    }
    public Grade findGrade(String studentId, String courseId) {
        String sid = norm(studentId), cid = norm(courseId);
        if (sid == null || cid == null) return null;
        int idx = GradeSearch.binarySearch(grades, sid, cid);
        return idx >= 0 ? grades.get(idx) : null;
    }

    public void deleteGrade(String studentId, String courseId) throws SmsException {
        if (findGrade(studentId, courseId) == null) {
            throw new NotFoundException("No grade recorded for student " + studentId + " in " + courseId + ".");
        }
        repo.deleteGrade(norm(studentId), norm(courseId));
        removeGradeFromMemory(norm(studentId), norm(courseId));
    }
    public double average(String studentId) {
        Student s = findStudent(studentId);
        if (s == null || s.getGrades().isEmpty()) return Double.NaN;
        double sum = 0;
        for (Grade g : s.getGrades()) sum += g.getScore();
        return sum / s.getGrades().size();
    }
    public void markAttendance(String studentId, String courseId, LocalDate date, AttendanceRecord.Status status) throws SmsException {
        if (date == null || status == null) throw new ValidationException("Date and status are required.");
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseId);
        if (!c.getEnrolledStudents().contains(s)) {
            throw new ValidationException(s.getName() + " is not enrolled in " + c.getCourseId() + ".");
        }
        repo.saveAttendance(new AttendanceRecord(s.getId(), c.getCourseId(), date, status));
        for (AttendanceRecord r : attendance) {
            if (r.getStudentId().equals(s.getId()) && r.getCourseId().equals(c.getCourseId()) && r.getDate().equals(date)) {
                r.setStatus(status);
                return;
            }
        }
        attendance.add(new AttendanceRecord(s.getId(), c.getCourseId(), date, status));
    }

    public List<AttendanceRecord> getAttendanceForCourse(String courseId) {
        String cid = norm(courseId);
        List<AttendanceRecord> out = new ArrayList<>();
        for (AttendanceRecord r : attendance) if (r.getCourseId().equals(cid)) out.add(r);
        MergeSort.sort(out, Comparator.comparing(AttendanceRecord::getDate).thenComparing(AttendanceRecord::getStudentId));
        return out;
    }
    public String transcript(String studentId) throws SmsException {
        Student s = requireStudent(studentId);
        StringBuilder sb = new StringBuilder();
        sb.append("OFFICIAL TRANSCRIPT\n").append("=".repeat(56)).append('\n');
        sb.append(String.format("Student: %s%nID:      %s%nIssued:  %s%n%n", s.getName(), s.getId(), LocalDate.now()));
        sb.append(String.format("%-10s %-26s %7s %6s%n", "Course", "Title", "Score", "Grade"));
        sb.append("-".repeat(56)).append('\n');
        List<Course> enrolled = getEnrolledCourses(s.getId());
        if (enrolled.isEmpty()) sb.append("(not enrolled in any course)\n");
        double sum = 0;
        int graded = 0;
        for (Course c : enrolled) {
            Grade g = findGrade(s.getId(), c.getCourseId());
            if (g == null) {
                sb.append(String.format("%-10s %-26s %7s %6s%n", c.getCourseId(), cut(c.getCourseName(), 26), "--", "--"));
            } else {
                sb.append(String.format("%-10s %-26s %7.1f %6s%n", c.getCourseId(), cut(c.getCourseName(), 26), g.getScore(), g.getLetter()));
                sum += g.getScore();
                graded++;
            }
        }
        sb.append("-".repeat(56)).append('\n');
        if (graded == 0) {
            sb.append("Average: n/a (no grades recorded)\n");
        } else {
            double avg = sum / graded;
            sb.append(String.format("Average: %.2f (%s)   Courses graded: %d of %d%n", avg, Grade.letter(avg), graded, enrolled.size()));
        }
        return sb.toString();
    }
    public String studentAttendanceReport(String studentId, String courseId) throws SmsException {
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseId);
        int[] t = tally(s.getId(), c.getCourseId());
        int present = t[0], late = t[1], absent = t[2], total = present + late + absent;
        if (total == 0) return "No attendance records found for " + s.getId() + " in " + c.getCourseId() + ".";
        return "ATTENDANCE REPORT\n"
                + "Student: " + s.getName() + " (" + s.getId() + ")\n"
                + "Course:  " + c.getCourseName() + " (" + c.getCourseId() + ")\n\n"
                + "Present: " + present + "\n"
                + "Late:    " + late + "\n"
                + "Absent:  " + absent + "\n"
                + String.format("Attendance: %.1f%%  (late counts as attended)", 100.0 * (present + late) / total);
    }
    public String attendanceReport(String courseId) throws SmsException {
        List<Course> list;
        if (courseId == null || courseId.trim().isEmpty()) {
            list = getCoursesSortedByName();
        } else {
            list = new ArrayList<>();
            list.add(requireCourse(courseId));
        }
        StringBuilder sb = new StringBuilder();
        sb.append("ATTENDANCE REPORT\n").append("=".repeat(64)).append('\n');
        if (list.isEmpty()) sb.append("(no courses yet)\n");
        for (Course c : list) {
            sb.append(String.format("%n%s - %s%n", c.getCourseId(), c.getCourseName()));
            List<Student> enrolled = getEnrolledStudents(c.getCourseId());
            if (enrolled.isEmpty()) {
                sb.append("  (no students enrolled)\n");
                continue;
            }
            sb.append(String.format("  %-10s %-22s %7s %5s %6s %6s%n", "ID", "Name", "Present", "Late", "Absent", "Rate"));
            for (Student s : enrolled) {
                int[] t = tally(s.getId(), c.getCourseId());
                int total = t[0] + t[1] + t[2];
                String rate = total == 0 ? "n/a" : String.format("%.0f%%", 100.0 * (t[0] + t[1]) / total);
                sb.append(String.format("  %-10s %-22s %7d %5d %6d %6s%n", s.getId(), cut(s.getName(), 22), t[0], t[1], t[2], rate));
            }
        }
        return sb.toString();
    }
    public String studentPerformanceReport(String studentId) throws SmsException {
        Student s = requireStudent(studentId);
        if (s.getGrades().isEmpty()) return "No grades found for Student ID: " + s.getId();
        double sum = 0, hi = Double.NEGATIVE_INFINITY, lo = Double.POSITIVE_INFINITY;
        for (Grade g : s.getGrades()) {
            sum += g.getScore();
            hi = Math.max(hi, g.getScore());
            lo = Math.min(lo, g.getScore());
        }
        double avg = sum / s.getGrades().size();
        return "PERFORMANCE REPORT\n"
                + "Student: " + s.getName() + " (" + s.getId() + ")\n\n"
                + String.format("Average: %.2f (%s)%n", avg, Grade.letter(avg))
                + "Highest: " + hi + "\n"
                + "Lowest:  " + lo + "\n"
                + "Remark:  " + (avg >= PASSING_AVERAGE ? "Passed" : "Needs Improvement");
    }
    public String performanceReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("PERFORMANCE REPORT (ALL COURSES)\n").append("=".repeat(64)).append('\n');
        sb.append(String.format("%n%-10s %-22s %5s %7s %6s %6s %8s%n", "Course", "Title", "Grad.", "Avg", "High", "Low", "Pass %"));
        sb.append("-".repeat(64)).append('\n');
        for (Course c : getCoursesSortedByName()) {
            int n = 0, pass = 0;
            double sum = 0, hi = Double.NEGATIVE_INFINITY, lo = Double.POSITIVE_INFINITY;
            for (Student s : c.getEnrolledStudents()) {
                Grade g = findGrade(s.getId(), c.getCourseId());
                if (g == null) continue;
                n++;
                sum += g.getScore();
                hi = Math.max(hi, g.getScore());
                lo = Math.min(lo, g.getScore());
                if (g.getScore() >= PASSING_AVERAGE) pass++;
            }
            if (n == 0) {
                sb.append(String.format("%-10s %-22s %5d %7s %6s %6s %8s%n", c.getCourseId(), cut(c.getCourseName(), 22), 0, "--", "--", "--", "--"));
            } else {
                sb.append(String.format("%-10s %-22s %5d %7.1f %6.1f %6.1f %7.0f%%%n",
                        c.getCourseId(), cut(c.getCourseName(), 22), n, sum / n, hi, lo, 100.0 * pass / n));
            }
        }

        List<Student> ranked = new ArrayList<>();
        for (Student s : students) if (!Double.isNaN(average(s.getId()))) ranked.add(s);
        MergeSort.sort(ranked, (a, b) -> Double.compare(average(b.getId()), average(a.getId())));
        sb.append(String.format("%nSTUDENT RANKING (by average)%n")).append("-".repeat(64)).append('\n');
        if (ranked.isEmpty()) sb.append("(no grades recorded yet)\n");
        int rank = 1;
        for (Student s : ranked) {
            double avg = average(s.getId());
            sb.append(String.format("%3d. %-10s %-26s %6.2f  %s%n", rank++, s.getId(), cut(s.getName(), 26), avg, Grade.letter(avg)));
        }
        return sb.toString();
    }
    private static final Comparator<Student> BY_STUDENT_NAME =
            Comparator.comparing((Student s) -> s.getName().toLowerCase()).thenComparing(Student::getId);
    private static final Comparator<Course> BY_COURSE_NAME =
            Comparator.comparing((Course c) -> c.getCourseName().toLowerCase()).thenComparing(Course::getCourseId);

    private static void link(Student s, Course c) {
        s.getCourses().add(c);
        c.getEnrolledStudents().add(s);
    }

    /** {present, late, absent} counts for one student in one course. */
    private int[] tally(String studentId, String courseId) {
        int[] t = new int[3];
        for (AttendanceRecord r : attendance) {
            if (!r.getStudentId().equals(studentId) || !r.getCourseId().equals(courseId)) continue;
            t[r.getStatus().ordinal()]++;
        }
        return t;
    }

    private void removeGradeFromMemory(String studentId, String courseId) {
        int idx = GradeSearch.binarySearch(grades, studentId, courseId);
        if (idx >= 0) {
            Grade g = grades.remove(idx);
            Student s = findStudent(studentId);
            if (s != null) s.getGrades().remove(g);
        }
    }

    private static String norm(String id) {
        if (id == null) return null;
        String t = id.trim().toUpperCase();
        return t.isEmpty() ? null : t;
    }

    private static String validId(String raw, String label) throws ValidationException {
        String id = norm(raw);
        if (id == null) throw new ValidationException(label + " is required.");
        if (!ID_PATTERN.matcher(id).matches()) {
            throw new ValidationException(label + " may only contain letters, numbers, '.', '-' or '_' (max 20 characters).");
        }
        return id;
    }

    private static String requireText(String value, String label) throws ValidationException {
        if (value == null || value.trim().isEmpty()) throw new ValidationException(label + " is required.");
        return value.trim();
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
