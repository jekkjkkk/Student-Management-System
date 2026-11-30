package com.mycompany.schoolmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class MainGui_1 extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JButton students, courses, enrollment, reports, logout;

    MainGui_1() {
        setTitle("Student Management System");
        setSize(300, 330);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Main Menu");
        title.setBounds(105, 15, 100, 25);
        add(title);

        students = makeButton("Students", 55);
        courses = makeButton("Courses", 95);
        enrollment = makeButton("Enrollment & Grades", 135);
        reports = makeButton("Reports", 175);
        logout = makeButton("Log Out", 230);
    }

    private JButton makeButton(String text, int y) {
        JButton b = new JButton(text);
        b.setBounds(25, y, 235, 32);
        b.addActionListener(this);
        add(b);
        return b;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == students) {
            new StudentGUI_1().setVisible(true);
        } else if (e.getSource() == courses) {
            new CourseGUI_1().setVisible(true);
        } else if (e.getSource() == enrollment) {
            new EnrollmentGUI_1().setVisible(true);
        } else if (e.getSource() == reports) {
            new ReportGUI_1().setVisible(true);
        } else if (e.getSource() == logout) {
            AppContext.reset();
            new LogInGui_1().setVisible(true);
        }
        this.dispose();
    }
}
