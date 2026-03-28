package edu.university.erp;

import com.formdev.flatlaf.FlatLightLaf;
import edu.university.erp.database.DatabaseManager;
import edu.university.erp.ui.LoginDialog;
// import edu.university.erp.ui.MainFrame;

import javax.swing.*;

/**
 * Main entry point for the University ERP System
 * Initializes database connections, sets Look & Feel, and shows login dialog
 */
public class Main {
    
    public static void main(String[] args) {
        // Set FlatLaf Look & Feel for modern UI
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf, using default Look & Feel");
        }
        
        // Initialize database connections
        try {
            DatabaseManager.initialize();
            System.out.println("Database initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Failed to connect to database. Please check your configuration.\n" + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Add shutdown hook to close database connections
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseManager.shutdown();
            System.out.println("Application closed");
        }));
        
        // Show login dialog on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog();
            loginDialog.setVisible(true);
        });
    }
}
