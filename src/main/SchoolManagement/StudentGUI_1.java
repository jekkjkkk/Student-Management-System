// Student Gui (add / update / delete / search / show all, saved to MySQL)

package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.model.Student;
import com.mycompany.schoolmanagement.service.SchoolService;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;

public class StudentGUI_1 extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JLabel Id, Name, SearchName;
    private JTextField idtxt, nametxt, seacrhtxt;
    private JButton Delete, Add, Update, Search, ShowAll, StudentBackbtn;
    private JTextArea StuArea;

    private SchoolService svc;

    StudentGUI_1() {
        try {
            svc = AppContext.service();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Cannot load data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("Student Management System");
        setSize(600, 600);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        StudentBackbtn = new JButton("Back");
        StudentBackbtn.setBounds(370, 450, 100, 25);
        StudentBackbtn.addActionListener(this);

        Id = new JLabel("ID : ");
        Id.setBounds(30, 30, 80, 25);

        idtxt = new JTextField();
        idtxt.setBounds(60, 30, 150, 25);

        Name = new JLabel("Name : ");
        Name.setBounds(225, 30, 50, 25);

        nametxt = new JTextField();
        nametxt.setBounds(275, 30, 180, 25);

        Add = new JButton("Add");
        Add.setBounds(30, 70, 100, 30);
        Add.addActionListener(this);

        Update = new JButton("Update");
        Update.setBounds(145, 70, 100, 30);
        Update.addActionListener(this);

        Delete = new JButton("Delete");
        Delete.setBounds(260, 70, 100, 30);
        Delete.addActionListener(this);

        SearchName = new JLabel("Search Name : ");
        SearchName.setBounds(30, 115, 100, 25);

        seacrhtxt = new JTextField();
        seacrhtxt.setBounds(135, 115, 150, 25);

        Search = new JButton("Search");
        Search.setBounds(30, 155, 100, 30);
        Search.addActionListener(this);

        ShowAll = new JButton("Show All (A-Z)");
        ShowAll.setBounds(145, 155, 150, 30);
        ShowAll.addActionListener(this);

        StuArea = new JTextArea();
        StuArea.setEditable(false);
        JScrollPane StuScroll = new JScrollPane(StuArea);
        StuScroll.setBounds(30, 205, 430, 240);
        add(StuScroll);

        add(StudentBackbtn);
        add(Id);
        add(idtxt);
        add(Name);
        add(nametxt);
        add(Add);
        add(Delete);
        add(Update);
        add(SearchName);
        add(seacrhtxt);
        add(Search);
        add(ShowAll);

        showList(svc.getStudentsSortedByName(), "No students yet.");
    }

    private void showList(List<Student> list, String emptyMessage) {
        StringBuilder sb = new StringBuilder();
        for (Student s : list) {
            sb.append("ID: ").append(s.getId())
              .append("   |   Name: ").append(s.getName())
              .append("   |   Courses: ").append(s.getCourses().size()).append("\n");
        }
        StuArea.setText(list.isEmpty() ? emptyMessage : sb.toString());
        StuArea.setCaretPosition(0);
    }

    private void clearFields() {
        idtxt.setText("");
        nametxt.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String id = idtxt.getText().trim();
        String name = nametxt.getText().trim();

        if (e.getSource() == StudentBackbtn) {
            new MainGui_1().setVisible(true);
            this.dispose();

        } else if (e.getSource() == Add) {
            if (id.isEmpty() || name.isEmpty()) {
                Ui.warn(this, "Please enter both ID and Name.");
                return;
            }
            Ui.run(this, () -> {
                svc.addStudent(id, name);
                clearFields();
                ShowAll.doClick();
                Ui.info(this, "Student added.");
            });

        } else if (e.getSource() == Update) {
            if (id.isEmpty() || name.isEmpty()) {
                Ui.warn(this, "Enter the ID of the student and the new Name.");
                return;
            }
            Ui.run(this, () -> {
                svc.updateStudent(id, name);
                clearFields();
                ShowAll.doClick();
                Ui.info(this, "Student updated.");
            });

        } else if (e.getSource() == Delete) {
            if (id.isEmpty()) {
                Ui.warn(this, "Enter the ID of the student to delete.");
                return;
            }
            Ui.run(this, () -> {
                Student s = svc.requireStudent(id);
                if (Ui.confirm(this, "Delete " + s.getName() + " (ID: " + s.getId()
                        + ") and all of their grades and attendance?")) {
                    svc.deleteStudent(id);
                    clearFields();
                    ShowAll.doClick();
                }
            });

        } else if (e.getSource() == Search) {
            String keyword = seacrhtxt.getText().trim();
            if (keyword.isEmpty()) {
                Ui.warn(this, "Enter a name to search.");
                return;
            }
            showList(svc.searchStudents(keyword), "No students found.");

        } else if (e.getSource() == ShowAll) {
            showList(svc.getStudentsSortedByName(), "No students yet.");
        }
    }
}
