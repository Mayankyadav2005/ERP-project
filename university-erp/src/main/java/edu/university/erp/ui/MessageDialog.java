package edu.university.erp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modern styled message dialogs with custom colors and icons
 */
public class MessageDialog {
    
    // Modern color scheme
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color ERROR_COLOR = new Color(231, 76, 60);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color INFO_COLOR = new Color(52, 152, 219);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    
    /**
     * Show success message with modern styling
     */
    public static void showSuccess(Component parent, String message) {
        showStyledDialog(parent, message, "Success", SUCCESS_COLOR, "✓");
    }
    
    /**
     * Show error message with modern styling
     */
    public static void showError(Component parent, String message) {
        showStyledDialog(parent, message, "Error", ERROR_COLOR, "✕");
    }
    
    /**
     * Show warning message with modern styling
     */
    public static void showWarning(Component parent, String message) {
        showStyledDialog(parent, message, "Warning", WARNING_COLOR, "⚠");
    }
    
    /**
     * Show info message with modern styling
     */
    public static void showInfo(Component parent, String message) {
        showStyledDialog(parent, message, "Information", INFO_COLOR, "ℹ");
    }
    
    /**
     * Show confirmation dialog with modern styling
     */
    public static boolean showConfirm(Component parent, String message) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Icon
        JLabel iconLabel = new JLabel("?");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        iconLabel.setForeground(INFO_COLOR);
        iconLabel.setPreferredSize(new Dimension(60, 60));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(iconLabel, BorderLayout.WEST);
        
        // Message
        JTextArea textArea = new JTextArea(message);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setForeground(TEXT_COLOR);
        textArea.setBackground(Color.WHITE);
        textArea.setEditable(false);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setBorder(new EmptyBorder(5, 0, 5, 0));
        panel.add(textArea, BorderLayout.CENTER);
        
        // Custom buttons
        Object[] options = {"Yes", "No"};
        JButton yesButton = createStyledButton("Yes", INFO_COLOR);
        JButton noButton = createStyledButton("No", new Color(149, 165, 166));
        
        int result = JOptionPane.showOptionDialog(
            parent,
            panel,
            "Confirm",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
        
        return result == JOptionPane.YES_OPTION;
    }
    
    private static void showStyledDialog(Component parent, String message, 
                                        String title, Color themeColor, String icon) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        iconLabel.setForeground(themeColor);
        iconLabel.setPreferredSize(new Dimension(60, 60));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(iconLabel, BorderLayout.WEST);
        
        // Message
        JTextArea textArea = new JTextArea(message);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setForeground(TEXT_COLOR);
        textArea.setBackground(Color.WHITE);
        textArea.setEditable(false);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setBorder(new EmptyBorder(5, 0, 5, 0));
        panel.add(textArea, BorderLayout.CENTER);
        
        // Create custom option pane
        JOptionPane pane = new JOptionPane(
            panel,
            JOptionPane.PLAIN_MESSAGE,
            JOptionPane.DEFAULT_OPTION
        );
        
        JDialog dialog = pane.createDialog(parent, title);
        
        // Style the OK button
        for (Component comp : pane.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel buttonPanel = (JPanel) comp;
                for (Component button : buttonPanel.getComponents()) {
                    if (button instanceof JButton) {
                        JButton btn = (JButton) button;
                        styleButton(btn, themeColor);
                    }
                }
            }
        }
        
        dialog.setVisible(true);
        dialog.dispose();
    }
    
    private static void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 25, 8, 25));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            Color original = color;
            Color darker = color.darker();
            
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(darker);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(original);
            }
        });
    }
    
    private static JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        styleButton(button, color);
        return button;
    }
}