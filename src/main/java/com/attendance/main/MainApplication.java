package com.attendance.main;

import com.attendance.ui.LoginFrame;
import com.attendance.util.DatabaseConnection;
import javax.swing.*;

public class MainApplication {

    public static void main(String[] args) {
        try {
            // Set Look and Feel
//            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Test database connection
        if (!DatabaseConnection.testConnection()) {
            JOptionPane.showMessageDialog(null, 
                "Tidak dapat terhubung ke database!\n" +
                "Pastikan MySQL server berjalan dan database 'student_attendance' sudah dibuat.", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Run application
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}