package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.model.AttendanceRecord;
import com.mycompany.schoolmanagement.service.SchoolService;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import javax.swing.*;

public class ReportGUI_1 extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JLabel RStudentID, RCourseID, RTip;
    private JTextField RStudentIdtxt, RCourseIdtxt;
    private JButton Transcript, AttendanceReport, PerformanceReport, MarkPresent, MarkAbsent, ReportBackbtn;
    private JTextArea reportArea;

    private SchoolService svc;

    ReportGUI_1() {
        try {
            svc = AppContext.service();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Cannot load data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("Student Management System");
        setSize(520, 600);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ReportBackbtn = new JButton("Back");
        ReportBackbtn.setBounds(370, 450, 100, 25);
        add(ReportBackbtn);

        RStudentID = new JLabel("Student ID : ");
        RStudentID.setBounds(30, 30, 80, 25);
        add(RStudentID);

        RStudentIdtxt = new JTextField();
        RStudentIdtxt.setBounds(115, 30, 100, 25);
        add(RStudentIdtxt);

        RCourseID = new JLabel("Course ID : ");
        RCourseID.setBounds(235, 30, 80, 25);
        add(RCourseID);

        RCourseIdtxt = new JTextField();
        RCourseIdtxt.setBounds(315, 30, 100, 25);
        add(RCourseIdtxt);

        Transcript = new JButton("Transcript");
        Transcript.setBounds(30, 70, 100, 30);
        add(Transcript);

        AttendanceReport = new JButton("Attendance Report");
        AttendanceReport.setBounds(145, 70, 150, 30);
        add(AttendanceReport);

        PerformanceReport = new JButton("Performance Report");
        PerformanceReport.setBounds(310, 70, 160, 30);
        add(PerformanceReport);

        MarkPresent = new JButton("Mark Present");
        MarkPresent.setBounds(30, 110, 130, 30);
        add(MarkPresent);

        MarkAbsent = new JButton("Mark Absent");
        MarkAbsent.setBounds(175, 110, 130, 30);
        add(MarkAbsent);

        RTip = new JLabel("Mark buttons record today. Leave Student ID empty for a whole-class report.");
        RTip.setFont(new Font("Tahoma", Font.PLAIN, 11));
        RTip.setBounds(30, 140, 440, 18);
        add(RTip);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane reportScroll = new JScrollPane(reportArea);
        reportScroll.setBounds(30, 160, 430, 280);
        add(reportScroll);

        ReportBackbtn.addActionListener(this);
        Transcript.addActionListener(this);
        AttendanceReport.addActionListener(this);
        PerformanceReport.addActionListener(this);
        MarkPresent.addActionListener(this);
        MarkAbsent.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String studentId = RStudentIdtxt.getText().trim();
        String courseId = RCourseIdtxt.getText().trim();

        if (e.getSource() == ReportBackbtn) {
            new MainGui_1().setVisible(true);
            this.dispose();

        } else if (e.getSource() == Transcript) {
            if (studentId.isEmpty()) {
                Ui.warn(this, "Please enter a Student ID.");
                return;
            }
            Ui.run(this, () -> show(svc.transcript(studentId)));

        } else if (e.getSource() == AttendanceReport) {
            if (courseId.isEmpty()) {
                Ui.warn(this, "Please enter a Course ID (and a Student ID for one student).");
                return;
            }
            Ui.run(this, () -> show(studentId.isEmpty()
                    ? svc.attendanceReport(courseId)
                    : svc.studentAttendanceReport(studentId, courseId)));

        } else if (e.getSource() == PerformanceReport) {
            Ui.run(this, () -> show(studentId.isEmpty()
                    ? svc.performanceReport()
                    : svc.studentPerformanceReport(studentId)));

        } else if (e.getSource() == MarkPresent) {
            mark(studentId, courseId, AttendanceRecord.Status.PRESENT);

        } else if (e.getSource() == MarkAbsent) {
            mark(studentId, courseId, AttendanceRecord.Status.ABSENT);
        }
    }

    private void mark(String studentId, String courseId, AttendanceRecord.Status status) {
        if (studentId.isEmpty() || courseId.isEmpty()) {
            Ui.warn(this, "Please enter a Student ID and Course ID.");
            return;
        }
        Ui.run(this, () -> {
            LocalDate today = LocalDate.now();
            svc.markAttendance(studentId, courseId, today, status);
            show(studentId.toUpperCase() + " marked " + status + " in " + courseId.toUpperCase() + " on " + today + ".");
        });
    }

    private void show(String text) {
        reportArea.setText(text);
        reportArea.setCaretPosition(0);
    }
}
