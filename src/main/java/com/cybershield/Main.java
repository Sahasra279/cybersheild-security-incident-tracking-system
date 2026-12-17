package com.cybershield;

import com.cybershield.database.DatabaseConnection;
import com.cybershield.ui.LoginFrame;

import javax.swing.*;

/**
 * Main application entry point for CYBERSHIELD – Security Incident Tracking System.
 */
public class Main {

    public static void main(String[] args) {
        // Enable anti-aliased text rendering for crisp cybersecurity UI
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            // Apply system native look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to default Swing Look and Feel
        }

        // Apply clean White/Light Theme UI defaults
        com.cybershield.utils.Theme.applyGlobalLightUI();

        // Initialize SQLite Database schema and sample data
        System.out.println("=================================================");
        System.out.println("CYBERSHIELD: SECURITY INCIDENT TRACKING SYSTEM");
        System.out.println("Initializing Database & SOC Security Services...");
        System.out.println("=================================================");
        
        DatabaseConnection.initializeDatabase();

        // Launch the Login Screen on the Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

