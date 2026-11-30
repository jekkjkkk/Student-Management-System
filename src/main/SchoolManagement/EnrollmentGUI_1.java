package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.exception.ValidationException;
import com.mycompany.schoolmanagement.model.Grade;
import com.mycompany.schoolmanagement.service.SchoolService;

import java.awt.Font;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EnrollmentGUI_1 extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel Enrollment_and_Grades;
    private JLabel EStudentID, ECourseID, EScore, ResultLabel;
    private JTextField EStudentIdtxt, ECourseIdtxt, EScoretxt;
    private JButton Enroll, Unenroll, RecordGrade, LookUpGrade, EnrollmentBackbtn;
    private JTextArea EnrollArea;
    private JScrollPane EnrollScroll;

    private SchoolService svc;

    EnrollmentGUI_1() {
        try {
            svc = AppContext.service();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Cannot load data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("Student Management System");
        setSize(520, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Enrollment_and_Grades = new JPanel();
        Enrollment_and_Grades.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(Enrollment_and_Grades);
        Enrollment_and_Grades.setLayout(null);

        Font f = new Font("Tahoma", Font.PLAIN, 14);

        EStudentID = new JLabel("Student ID : ");
        EStudentID.setFont(f);
        EStudentID.setBounds(30, 30, 95, 25);
        Enrollment_and_Grades.add(EStudentID);

        EStudentIdtxt = new JTextField();
        EStudentIdtxt.setFont(f);
        EStudentIdtxt.setBounds(125, 30, 95, 25);
        Enrollment_and_Grades.add(EStudentIdtxt);

        ECourseID = new JLabel("Course ID : ");
        ECourseID.setFont(f);
        ECourseID.setBounds(235, 30, 80, 25);
        Enrollment_and_Grades.add(ECourseID);

        ECourseIdtxt = new JTextField();
        ECourseIdtxt.setFont(f);
        ECourseIdtxt.setBounds(315, 30, 100, 25);
        Enrollment_and_Grades.add(ECourseIdtxt);

        EScore = new JLabel("Score : ");
        EScore.setFont(f);
        EScore.setBounds(30, 70, 80, 25);
        Enrollment_and_Grades.add(EScore);

        EScoretxt = new JTextField();
        EScoretxt.setFont(f);
        EScoretxt.setBounds(125, 70, 95, 25);
        Enrollment_and_Grades.add(EScoretxt);

        Enroll = new JButton("Enroll");
        Enroll.setFont(f);
        Enroll.setBounds(30, 115, 100, 30);
        Enroll.addActionListener(e -> {
            String studentId = EStudentIdtxt.getText().trim();
            String courseId = ECourseIdtxt.getText().trim();
            if (studentId.isEmpty() || courseId.isEmpty()) {
                JOptionPane.showMessageDialog(Enroll, "Enter Student ID and Course ID");
                return;
            }
            Ui.run(this, () -> {
                svc.enroll(studentId, courseId);
                EnrollArea.append("Enrolled: Student " + studentId.toUpperCase()
                        + " in Course " + courseId.toUpperCase() + "\n");
                ResultLabel.setText("Enrolled.");
            });
        });
        Enrollment_and_Grades.add(Enroll);

        Unenroll = new JButton("Unenroll");
        Unenroll.setFont(f);
        Unenroll.setBounds(145, 115, 100, 30);
        Unenroll.addActionListener(e -> {
            String studentId = EStudentIdtxt.getText().trim();
            String courseId = ECourseIdtxt.getText().trim();
            if (studentId.isEmpty() || courseId.isEmpty()) {
                JOptionPane.showMessageDialog(Unenroll, "Enter Student ID and Course ID");
                return;
            }
            Ui.run(this, () -> {
                if (Ui.confirm(this, "Remove this enrollment and any grade recorded for it?")) {
                    svc.unenroll(studentId, courseId);
                    EnrollArea.append("Unenrolled: Student " + studentId.toUpperCase()
                            + " from Course " + courseId.toUpperCase() + "\n");
                    ResultLabel.setText("Unenrolled.");
                }
            });
        });
        Enrollment_and_Grades.add(Unenroll);

        RecordGrade = new JButton("Record / Update Grade");
        RecordGrade.setFont(f);
        RecordGrade.setBounds(260, 115, 190, 30);
        RecordGrade.addActionListener(e -> {
            String studentId = EStudentIdtxt.getText().trim();
            String courseId = ECourseIdtxt.getText().trim();
            String scoreText = EScoretxt.getText().trim();
            if (studentId.isEmpty() || courseId.isEmpty() || scoreText.isEmpty()) {
                JOptionPane.showMessageDialog(RecordGrade, "Enter Student ID, Course ID and Score");
                return;
            }
            Ui.run(this, () -> {
                double score;
                try {
                    score = Double.parseDouble(scoreText);
                } catch (NumberFormatException ex) {
                    throw new ValidationException("Score must be a number between 0 and 100.");
                }
                Grade g = svc.setGrade(studentId, courseId, score);
                EnrollArea.append("Grade saved: Student " + g.getStudentId() + " in " + g.getCourseId()
                        + " = " + g.getScore() + " (" + g.getLetter() + ")\n");
                ResultLabel.setText("Grade saved.");
            });
        });
        Enrollment_and_Grades.add(RecordGrade);

        LookUpGrade = new JButton("Look Up Grade");
        LookUpGrade.setFont(f);
        LookUpGrade.setBounds(30, 155, 150, 30);
        LookUpGrade.addActionListener(e -> {
            String studentId = EStudentIdtxt.getText().trim();
            String courseId = ECourseIdtxt.getText().trim();
            if (studentId.isEmpty() || courseId.isEmpty()) {
                JOptionPane.showMessageDialog(LookUpGrade, "Enter Student ID and Course ID");
                return;
            }
            Ui.run(this, () -> {
                svc.requireStudent(studentId);
                svc.requireCourse(courseId);
                Grade g = svc.findGrade(studentId, courseId);          // binary search
                if (g == null) {
                    ResultLabel.setText("No grade recorded yet for this student in this course.");
                } else {
                    EScoretxt.setText(String.valueOf(g.getScore()));
                    ResultLabel.setText("Score: " + g.getScore() + "  (" + g.getLetter() + ")");
                }
            });
        });
        Enrollment_and_Grades.add(LookUpGrade);

        ResultLabel = new JLabel(" ");
        ResultLabel.setFont(f);
        ResultLabel.setBounds(30, 195, 430, 25);
        Enrollment_and_Grades.add(ResultLabel);

        EnrollArea = new JTextArea();
        EnrollArea.setEditable(false);
        EnrollScroll = new JScrollPane(EnrollArea);
        EnrollScroll.setBounds(30, 230, 430, 210);
        Enrollment_and_Grades.add(EnrollScroll);

        EnrollmentBackbtn = new JButton("Back");
        EnrollmentBackbtn.setFont(f);
        EnrollmentBackbtn.setBounds(370, 450, 100, 25);
        EnrollmentBackbtn.addActionListener(e -> {
            new MainGui_1().setVisible(true);
            this.dispose();
        });
        Enrollment_and_Grades.add(EnrollmentBackbtn);
    }
}
