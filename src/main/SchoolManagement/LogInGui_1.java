package com.mycompany.schoolmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 *
 * @author Mcraven
 */
public class LogInGui_1 extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private JLabel user, pass, reg;
    private JTextField user1;
    private JButton logi, regButton;
    private JPasswordField pass1;

    LogInGui_1() {
        setTitle("Student Management System");
        setSize(300, 300);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        user = new JLabel("Username : ");
        user.setBounds(30, 30, 80, 25);
        add(user);

        pass = new JLabel("Password : ");
        pass.setBounds(30, 60, 80, 25);
        add(pass);

        user1 = new JTextField();
        user1.setBounds(105, 30, 110, 25);
        add(user1);

        pass1 = new JPasswordField();
        pass1.setBounds(105, 60, 110, 25);
        add(pass1);

        logi = new JButton("Log In");
        logi.setBounds(15, 90, 250, 30);
        logi.addActionListener(this);
        add(logi);

        reg = new JLabel("Doesn't Have Account? ");
        reg.setBounds(30, 125, 150, 25);
        add(reg);

        regButton = new JButton("Register");
        regButton.setBounds(15, 150, 250, 30);
        regButton.addActionListener(this);
        add(regButton);

        if (AppContext.isDemoMode()) {
            JLabel demo = new JLabel("Demo mode (not saved): admin / 1234");
            demo.setBounds(15, 195, 260, 25);
            add(demo);
        }

        getRootPane().setDefaultButton(logi);   // pressing Enter logs in
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logi) {
            String username = user1.getText().trim();
            String password = new String(pass1.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                        "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Ui.run(this, () -> {
                if (AppContext.repo().authenticate(username, password)) {
                    AppContext.service();          // load students/courses/grades from the database
                    new MainGui_1().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            });
        } else if (e.getSource() == regButton) {
            new RegisGui_1().setVisible(true);
            this.dispose();
        }
    }
}
