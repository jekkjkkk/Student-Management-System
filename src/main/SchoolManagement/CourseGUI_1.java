package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.model.Course;
import com.mycompany.schoolmanagement.service.SchoolService;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CourseGUI_1 extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JLabel CourseID, CourseNameAdd, CourseNamesearch;
    private JTextField CourseIdtxt, CourseNametxt, CrouseNamesearchtxt;
    private JButton CDelete, CAdd, CUpdate, CSearch, CShowAll, CourseBackbtn;
    private JTable courseTable;
    private DefaultTableModel courseModel;
    private JScrollPane courseScroll;

    private SchoolService svc;

    CourseGUI_1() {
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

        CourseBackbtn = new JButton("Back");
        CourseBackbtn.setBounds(370, 450, 100, 25);
        add(CourseBackbtn);

        CourseID = new JLabel("Course ID : ");
        CourseID.setBounds(30, 30, 80, 25);
        add(CourseID);

        CourseIdtxt = new JTextField();
        CourseIdtxt.setBounds(110, 30, 100, 25);
        add(CourseIdtxt);

        CourseNameAdd = new JLabel("Name : ");
        CourseNameAdd.setBounds(225, 30, 50, 25);
        add(CourseNameAdd);

        CourseNametxt = new JTextField();
        CourseNametxt.setBounds(275, 30, 180, 25);
        add(CourseNametxt);

        CAdd = new JButton("Add");
        CAdd.setBounds(30, 70, 100, 30);
        add(CAdd);

        CUpdate = new JButton("Update");
        CUpdate.setBounds(145, 70, 100, 30);
        add(CUpdate);

        CDelete = new JButton("Delete");
        CDelete.setBounds(260, 70, 100, 30);
        add(CDelete);

        CourseNamesearch = new JLabel("Search Course : ");
        CourseNamesearch.setBounds(30, 115, 100, 25);
        add(CourseNamesearch);

        CrouseNamesearchtxt = new JTextField();
        CrouseNamesearchtxt.setBounds(135, 115, 150, 25);
        add(CrouseNamesearchtxt);

        CSearch = new JButton("Search");
        CSearch.setBounds(30, 155, 100, 30);
        add(CSearch);

        CShowAll = new JButton("Show All (A-Z)");
        CShowAll.setBounds(145, 155, 150, 30);
        add(CShowAll);

        courseModel = new DefaultTableModel(new String[]{"Course ID", "Course Name", "Enrolled"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(courseModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // clicking a row copies it into the text fields, ready to update or delete
        courseTable.getSelectionModel().addListSelectionListener(ev -> {
            int r = courseTable.getSelectedRow();
            if (!ev.getValueIsAdjusting() && r >= 0) {
                CourseIdtxt.setText(courseModel.getValueAt(r, 0).toString());
                CourseNametxt.setText(courseModel.getValueAt(r, 1).toString());
            }
        });

        courseScroll = new JScrollPane(courseTable);
        courseScroll.setBounds(30, 205, 430, 240);
        add(courseScroll);

        CourseBackbtn.addActionListener(this);
        CAdd.addActionListener(this);
        CUpdate.addActionListener(this);
        CDelete.addActionListener(this);
        CSearch.addActionListener(this);
        CShowAll.addActionListener(this);

        fillTable(svc.getCoursesSortedByName());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String courseId = CourseIdtxt.getText().trim();
        String courseName = CourseNametxt.getText().trim();
        String keyword = CrouseNamesearchtxt.getText().trim();

        if (e.getSource() == CourseBackbtn) {
            new MainGui_1().setVisible(true);
            this.dispose();

        } else if (e.getSource() == CAdd) {
            if (courseId.isEmpty() || courseName.isEmpty()) {
                Ui.warn(this, "Please enter a Course ID and Name.");
                return;
            }
            Ui.run(this, () -> {
                svc.addCourse(courseId, courseName);
                clearFields();
                showAllCourses();
                Ui.info(this, "Course added.");
            });

        } else if (e.getSource() == CUpdate) {
            if (courseId.isEmpty() || courseName.isEmpty()) {
                Ui.warn(this, "Please enter a Course ID and the new Name.");
                return;
            }
            Ui.run(this, () -> {
                svc.updateCourse(courseId, courseName);
                clearFields();
                showAllCourses();
                Ui.info(this, "Course updated.");
            });

        } else if (e.getSource() == CDelete) {
            if (courseId.isEmpty()) {
                Ui.warn(this, "Please enter a Course ID.");
                return;
            }
            Ui.run(this, () -> {
                Course c = svc.requireCourse(courseId);
                if (Ui.confirm(this, "Delete " + c.getCourseName() + " and all of its grades and attendance?")) {
                    svc.deleteCourse(courseId);
                    clearFields();
                    showAllCourses();
                    Ui.info(this, "Course deleted.");
                }
            });

        } else if (e.getSource() == CSearch) {
            if (keyword.isEmpty()) {
                Ui.warn(this, "Please enter a course to search.");
                return;
            }
            List<Course> found = svc.searchCourses(keyword);
            fillTable(found);
            if (found.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No course found for: " + keyword);
            }

        } else if (e.getSource() == CShowAll) {
            showAllCourses();
        }
    }

    private void showAllCourses() {
        fillTable(svc.getCoursesSortedByName());
    }

    private void fillTable(List<Course> list) {
        courseModel.setRowCount(0);
        for (Course c : list) {
            courseModel.addRow(new Object[]{c.getCourseId(), c.getCourseName(), c.getEnrolledStudents().size()});
        }
    }

    private void clearFields() {
        CourseIdtxt.setText("");
        CourseNametxt.setText("");
        CrouseNamesearchtxt.setText("");
    }
}
