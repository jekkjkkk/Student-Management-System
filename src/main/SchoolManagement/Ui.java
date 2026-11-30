package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.exception.SmsException;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Small helper so every button handler reports errors in a dialog instead of crashing. */
final class Ui {
    private Ui() { }

    interface Action {
        void run() throws Exception;
    }

    static void run(Component parent, Action action) {
        try {
            action.run();
        } catch (SmsException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            JOptionPane.showMessageDialog(parent, "Something went wrong: " + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Missing Info", JOptionPane.WARNING_MESSAGE);
    }

    static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
