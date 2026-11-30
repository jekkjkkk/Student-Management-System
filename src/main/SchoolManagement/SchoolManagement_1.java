package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.db.DBConnection;
import com.mycompany.schoolmanagement.db.DatabaseInitializer;
import com.mycompany.schoolmanagement.db.InMemoryRepository;
import com.mycompany.schoolmanagement.db.JdbcRepository;
import com.mycompany.schoolmanagement.exception.SmsException;

import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class SchoolManagement_1 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try (Connection test = DBConnection.get()) {
                DatabaseInitializer.ensureSchema();
                test.isValid(2);
                AppContext.init(new JdbcRepository(), false);
            } catch (SQLException e) {
                int choice = JOptionPane.showConfirmDialog(null,
                        "Could not connect to MySQL:\n" + e.getMessage()
                                + "\n\nContinue in demo mode? Nothing will be saved.\nDemo login: admin / 1234",
                        "Database unavailable", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) return;
                InMemoryRepository demo = new InMemoryRepository();
                try {
                    demo.registerUser("Administrator", "admin", "1234");
                } catch (SmsException impossible) {
                    throw new IllegalStateException(impossible);
                }
                AppContext.init(demo, true);
            }
            new LogInGui_1().setVisible(true);
        });
    }
}
