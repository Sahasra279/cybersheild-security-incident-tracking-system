package com.cybershield.ui;

import com.cybershield.dao.UserDAO;
import com.cybershield.models.User;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Authentication login frame for CyberShield Security Operations Center.
 * Automatically directs Administrators to the Administrator Dashboard and
 * Security Analysts to the dedicated Analyst Workspace (Requirement 2.D).
 */
public class LoginFrame extends JFrame {

    private final UserDAO userDAO;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;
    private JButton btnLogin;

    public LoginFrame() {
        super("CYBERSHIELD — SOC SYSTEM LOGIN");
        this.userDAO = new UserDAO();

        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 620);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(Theme.BG_DARK);
        mainPanel.setBorder(new EmptyBorder(32, 40, 24, 40));

        // Top Brand & Icon Area
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Theme.drawShieldIcon(g2, getWidth() / 2 - 32, 8, 64);
            }
        };
        brandPanel.setOpaque(false);
        brandPanel.setPreferredSize(new Dimension(400, 150));
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        brandPanel.add(Box.createVerticalStrut(80));

        JLabel lblTitle = new JLabel("CYBERSHIELD");
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("SECURITY OPERATIONS CENTER");
        lblSub.setFont(Theme.FONT_SMALL);
        lblSub.setForeground(Theme.ACCENT_CYAN);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTracker = new JLabel("INCIDENT TRACKING SYSTEM");
        lblTracker.setFont(Theme.FONT_SMALL);
        lblTracker.setForeground(Theme.TEXT_MUTED);
        lblTracker.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(lblTitle);
        brandPanel.add(Box.createVerticalStrut(2));
        brandPanel.add(lblSub);
        brandPanel.add(lblTracker);

        mainPanel.add(brandPanel, BorderLayout.NORTH);

        // Center Form Card
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblUser = new JLabel("Username / Analyst ID");
        lblUser.setFont(Theme.FONT_BODY_BOLD);
        lblUser.setForeground(Theme.TEXT_PRIMARY);

        txtUsername = Theme.createTextField();
        txtUsername.setMaximumSize(new Dimension(400, 38));
        txtUsername.setPreferredSize(new Dimension(400, 38));
        txtUsername.setText("admin");

        JLabel lblPass = new JLabel("Security Password");
        lblPass.setFont(Theme.FONT_BODY_BOLD);
        lblPass.setForeground(Theme.TEXT_PRIMARY);

        txtPassword = Theme.createPasswordField();
        txtPassword.setMaximumSize(new Dimension(400, 38));
        txtPassword.setPreferredSize(new Dimension(400, 38));
        txtPassword.setText("admin123");

        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        };
        txtUsername.addKeyListener(enterListener);
        txtPassword.addKeyListener(enterListener);

        lblError = new JLabel(" ");
        lblError.setFont(Theme.FONT_SMALL);
        lblError.setForeground(Theme.SEVERITY_CRITICAL);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnLogin = Theme.createButton("AUTHENTICATE & ENTER", Theme.ACCENT_BLUE, Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(400, 42));
        btnLogin.setPreferredSize(new Dimension(400, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> performLogin());

        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(14));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(8));
        card.add(lblError);
        card.add(Box.createVerticalStrut(12));
        card.add(btnLogin);

        mainPanel.add(card, BorderLayout.CENTER);

        // Bottom Demo Role Shortcuts (Quick demo for presentation)
        JPanel demoPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        demoPanel.setOpaque(false);

        JLabel lblDemo = new JLabel("Quick-Fill Demo Credentials:", SwingConstants.CENTER);
        lblDemo.setFont(Theme.FONT_SMALL);
        lblDemo.setForeground(Theme.TEXT_DIM);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        btnRow.setOpaque(false);

        JButton btnFillAdmin = Theme.createButton("Admin", Theme.BG_CARD, Theme.ACCENT_SKY);
        btnFillAdmin.setFont(Theme.FONT_SMALL);
        btnFillAdmin.addActionListener(e -> {
            txtUsername.setText("admin");
            txtPassword.setText("admin123");
            lblError.setText("Role: Administrator");
            lblError.setForeground(Theme.ACCENT_SKY);
        });

        JButton btnFillAnalyst = Theme.createButton("Analyst", Theme.BG_CARD, Theme.STATUS_RESOLVED);
        btnFillAnalyst.setFont(Theme.FONT_SMALL);
        btnFillAnalyst.addActionListener(e -> {
            txtUsername.setText("analyst");
            txtPassword.setText("analyst123");
            lblError.setText("Role: Security Analyst");
            lblError.setForeground(Theme.STATUS_RESOLVED);
        });

        JButton btnFillLead = Theme.createButton("Lead", Theme.BG_CARD, Theme.STATUS_RESOLVED);
        btnFillLead.setFont(Theme.FONT_SMALL);
        btnFillLead.addActionListener(e -> {
            txtUsername.setText("soc_lead");
            txtPassword.setText("analyst123");
            lblError.setText("Role: Lead Analyst");
            lblError.setForeground(Theme.STATUS_RESOLVED);
        });

        JButton btnFillHunter = Theme.createButton("Hunter", Theme.BG_CARD, Theme.STATUS_RESOLVED);
        btnFillHunter.setFont(Theme.FONT_SMALL);
        btnFillHunter.addActionListener(e -> {
            txtUsername.setText("threat_hunter");
            txtPassword.setText("analyst123");
            lblError.setText("Role: Threat Hunter");
            lblError.setForeground(Theme.STATUS_RESOLVED);
        });

        btnRow.add(btnFillAdmin);
        btnRow.add(btnFillAnalyst);
        btnRow.add(btnFillLead);
        btnRow.add(btnFillHunter);

        demoPanel.add(lblDemo);
        demoPanel.add(btnRow);

        mainPanel.add(demoPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter both username and password.");
            return;
        }

        lblError.setForeground(Theme.TEXT_MUTED);
        lblError.setText("Verifying credentials with PBKDF2...");
        btnLogin.setEnabled(false);

        // Authenticate via database
        User user = userDAO.authenticate(username, password);

        if (user != null) {
            lblError.setForeground(Theme.STATUS_RESOLVED);
            lblError.setText("Access Granted: " + user.getRole() + ". Opening SOC Workspace...");

            Timer timer = new Timer(300, evt -> {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    // Route dynamically based on actual database role (Requirement 2.D)
                    if (user.isAdmin()) {
                        new DashboardFrame(user).setVisible(true);
                    } else {
                        new AnalystDashboardFrame(user).setVisible(true);
                    }
                });
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            lblError.setForeground(Theme.SEVERITY_CRITICAL);
            lblError.setText("Access Denied: Invalid username or security credentials.");
            btnLogin.setEnabled(true);
            txtPassword.requestFocus();
        }
    }
}
