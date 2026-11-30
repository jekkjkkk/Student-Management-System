package com.mycompany.schoolmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 *
 * @author Mcraven
 */
public class RegisGui_1 extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JLabel Fname, Pass1, Pass, User, title;
    private JTextField User1, Fname1;
    private JPasswordField Pass2, Pass3;     // were plain JTextFields, so passwords showed on screen
    private JButton sub, back;

    RegisGui_1() {
        setTitle("Student Management System");
        setSize(350, 300);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        title = new JLabel("Registration! ");
        title.setBounds(30, 0, 120, 25);
        add(title);

        Fname = new JLabel("Enter Full Name: ");
        Fname.setBounds(30, 40, 120, 25);
        add(Fname);

        Fname1 = new JTextField();
        Fname1.setBounds(160, 40, 150, 25);
        add(Fname1);

        User = new JLabel("Enter Username: ");
        User.setBounds(30, 85, 120, 25);
        add(User);

        User1 = new JTextField();
        User1.setBounds(160, 85, 150, 25);
        add(User1);

        Pass = new JLabel("Enter a Password: ");
        Pass.setBounds(30, 125, 120, 25);
        add(Pass);

        Pass2 = new JPasswordField();
        Pass2.setBounds(160, 125, 150, 25);
        add(Pass2);

        Pass1 = new JLabel("Confirm Password: ");    // was a second "Enter a Password"
        Pass1.setBounds(30, 165, 120, 25);
        add(Pass1);

        Pass3 = new JPasswordField();
        Pass3.setBounds(160, 165, 150, 25);
        add(Pass3);

        sub = new JButton("Submit");
        sub.setBounds(30, 205, 95, 25);
        sub.addActionListener(this);                // Submit had no listener before
        add(sub);

        back = new JButton("Back");
        back.setBounds(160, 205, 95, 25);
        back.addActionListener(this);
        add(back);

        getRootPane().setDefaultButton(sub);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == back) {
            new LogInGui_1().setVisible(true);
            this.dispose();

        }  else if (e.getSource() == sub) {
    String fullName = Fname1.getText().trim();
    String username = User1.getText().trim();
    String password = Pass2.getText();
    String confirm = Pass3.getText();

    if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill in all fields.");
        return;
    }
    if (!password.equals(confirm)) {
        JOptionPane.showMessageDialog(this, "The two passwords do not match.");
        return;
    }
    Ui.run(this, () -> {
        AppContext.repo().registerUser(fullName, username, password);
        JOptionPane.showMessageDialog(this, "Account created. You can log in now.");
        new LogInGui_1().setVisible(true);
        this.dispose();
    });
}
    }
}
