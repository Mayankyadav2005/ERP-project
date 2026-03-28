package edu.university.erp.ui;

import edu.university.erp.service.AuthService;
import edu.university.erp.service.SessionManager;
import edu.university.erp.service.ValidationService;
import edu.university.erp.util.Constants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    
    private JPanel contentPanel;
    private JPanel maintenanceBanner;
    private Timer maintenanceCheckTimer;
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SIDEBAR_COLOR = new Color(44, 62, 80);
    private static final Color CONTENT_BG = new Color(236, 240, 241);
    private static final Color WARNING_COLOR = new Color(231, 76, 60);
    
    public MainFrame() {
        setTitle(Constants.APP_NAME);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        initComponents();
        startMaintenanceCheck();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(CONTENT_BG);
        
        maintenanceBanner = createMaintenanceBanner();
        add(maintenanceBanner, BorderLayout.NORTH);
        maintenanceBanner.setVisible(false);
        
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CONTENT_BG);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(contentPanel, BorderLayout.CENTER);
        
        setJMenuBar(createMenuBar());
    }
    
    private JPanel createMaintenanceBanner() {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        banner.setBackground(WARNING_COLOR);
        banner.setBorder(new EmptyBorder(12, 20, 12, 20));
        
        JLabel icon = new JLabel("⚠");
        icon.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        icon.setForeground(Color.WHITE);
        
        JLabel label = new JLabel(" MAINTENANCE MODE - View Only (No Changes Allowed)");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        
        banner.add(icon);
        banner.add(label);
        return banner;
    }
    
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(189, 195, 199)));
        
        JMenu accountMenu = new JMenu("  👤 Account  ");
        accountMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        styleMenu(accountMenu);
        
        JMenuItem changePasswordItem = createMenuItem("🔑 Change Password");
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        accountMenu.add(changePasswordItem);
        
        accountMenu.addSeparator();
        
        JMenuItem logoutItem = createMenuItem("🚪 Logout");
        logoutItem.addActionListener(e -> handleLogout());
        accountMenu.add(logoutItem);
        
        menuBar.add(accountMenu);
        
        JMenu helpMenu = new JMenu("  ❓ Help  ");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        styleMenu(helpMenu);
        
        JMenuItem aboutItem = createMenuItem("ℹ️ About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(helpMenu);
        menuBar.add(Box.createHorizontalGlue());
        
        JLabel userLabel = new JLabel("👋 " + SessionManager.getInstance().getCurrentUsername() + "  ");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(new Color(127, 140, 141));
        userLabel.setBorder(new EmptyBorder(0, 10, 0, 10));
        menuBar.add(userLabel);
        
        return menuBar;
    }
    
    private void styleMenu(JMenu menu) {
        menu.setOpaque(true);
        menu.setBackground(Color.WHITE);
        menu.setForeground(new Color(44, 62, 80));
        menu.getPopupMenu().setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
    }
    
    private JMenuItem createMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setBackground(Color.WHITE);
        item.setForeground(new Color(44, 62, 80));
        item.setBorder(new EmptyBorder(8, 15, 8, 15));
        item.setOpaque(true);
        
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(CONTENT_BG);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(Color.WHITE);
            }
        });
        
        return item;
    }
    
    private void startMaintenanceCheck() {
        maintenanceCheckTimer = new Timer(5000, e -> updateMaintenanceBanner());
        maintenanceCheckTimer.start();
        updateMaintenanceBanner();
    }
    
    private void updateMaintenanceBanner() {
        boolean maintenanceMode = ValidationService.isMaintenanceModeActive();
        maintenanceBanner.setVisible(maintenanceMode);
    }
    
    public void showStudentDashboard() {
        contentPanel.removeAll();
        contentPanel.add(new StudentDashboard(this), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    public void showInstructorDashboard() {
        contentPanel.removeAll();
        contentPanel.add(new InstructorDashboard(this), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    public void showAdminDashboard() {
        contentPanel.removeAll();
        contentPanel.add(new AdminDashboard(this), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("🔑 Change Your Password");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(titleLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        JPasswordField oldPasswordField = createStyledPasswordField("Current Password");
        JPasswordField newPasswordField = createStyledPasswordField("New Password");
        JPasswordField confirmPasswordField = createStyledPasswordField("Confirm New Password");
        
        addFormField(formPanel, "Current Password", oldPasswordField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        addFormField(formPanel, "New Password", newPasswordField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        addFormField(formPanel, "Confirm Password", confirmPasswordField);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JButton cancelButton = createSecondaryButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        JButton changeButton = createPrimaryButton("Change Password");
        changeButton.addActionListener(e -> {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            String message = AuthService.changePassword(oldPassword, newPassword, confirmPassword);
            
            if (message.contains("successfully")) {
                MessageDialog.showSuccess(this, message);
                dialog.dispose();
            } else {
                MessageDialog.showError(this, message);
            }
        });
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(changeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void addFormField(JPanel panel, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(new Color(44, 62, 80));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(field);
    }
    
    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    new EmptyBorder(7, 11, 7, 11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
        
        return field;
    }
    
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 25, 10, 25));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }
    
    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(new Color(44, 62, 80));
        button.setBackground(new Color(236, 240, 241));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 25, 10, 25));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(220, 225, 227));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(236, 240, 241));
            }
        });
        
        return button;
    }
    
    private void handleLogout() {
        boolean confirm = MessageDialog.showConfirm(this, "Are you sure you want to logout?");
        
        if (confirm) {
            if (maintenanceCheckTimer != null) {
                maintenanceCheckTimer.stop();
            }
            
            AuthService.logout();
            dispose();
            
            SwingUtilities.invokeLater(() -> {
                LoginDialog loginDialog = new LoginDialog();
                loginDialog.setVisible(true);
            });
        }
    }
    
    private void showAboutDialog() {
        String message = Constants.APP_NAME + "\n" +
                        "Version: " + Constants.APP_VERSION + "\n\n" +
                        "A comprehensive university management system\n" +
                        "for managing courses, enrollments, and grades.\n\n" +
                        "Current User: " + SessionManager.getInstance().getCurrentUsername();
        
        MessageDialog.showInfo(this, message);
    }
}