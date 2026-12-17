package com.cybershield.ui;

import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * User Management Module for Administrators (Requirement 8).
 * Enables creating, listing, role re-assignment, and deleting SOC operators
 * with PBKDF2 password security and application-level authorization.
 */
public class UserManagementPanel extends JPanel {

    private final IncidentService incidentService;
    private final User currentUser;
    private final Runnable onDataChangeCallback;

    private JTable userTable;
    private DefaultTableModel userTableModel;
    private JTextField txtNewUsername;
    private JPasswordField txtNewPassword;
    private JComboBox<String> cbNewRole;
    private JComboBox<String> cbUpdateRole;

    public UserManagementPanel(IncidentService incidentService, User currentUser, Runnable onDataChangeCallback) {
        this.incidentService = incidentService;
        this.currentUser = currentUser;
        this.onDataChangeCallback = onDataChangeCallback;

        initComponents();
        refreshUsers();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("SOC OPERATOR & USER MANAGEMENT");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_CYAN);

        JLabel subtitle = new JLabel("Manage operator identities, assign roles (Administrator, Security Analyst), and control SOC console access.");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Access check
        if (!incidentService.canManageUsers(currentUser)) {
            JPanel accessDenied = Theme.createCardPanel();
            accessDenied.setLayout(new GridBagLayout());
            JLabel lblDenied = new JLabel("ACCESS RESTRICTED: Administrator privileges required to manage SOC users.");
            lblDenied.setFont(Theme.FONT_HEADER);
            lblDenied.setForeground(Theme.SEVERITY_CRITICAL);
            accessDenied.add(lblDenied);
            add(accessDenied, BorderLayout.CENTER);
            return;
        }

        // Center: Users Table and Add User Form
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);

        // Table Panel (Left)
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);

        JLabel lblList = new JLabel("REGISTERED SOC ACCOUNTS");
        lblList.setFont(Theme.FONT_HEADER);
        lblList.setForeground(Theme.TEXT_PRIMARY);
        tablePanel.add(lblList, BorderLayout.NORTH);

        String[] cols = {"User ID", "Username", "Role"};
        userTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(userTableModel);
        Theme.applyTableTheme(userTable);

        JScrollPane sp = new JScrollPane(userTable);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        tablePanel.add(sp, BorderLayout.CENTER);

        // Role update & Delete Bar under table
        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableActions.setOpaque(false);

        JLabel lblChange = new JLabel("Change Selected Role:");
        lblChange.setFont(Theme.FONT_BODY_BOLD);
        lblChange.setForeground(Theme.TEXT_PRIMARY);

        cbUpdateRole = Theme.createComboBox(Theme.ROLES);
        cbUpdateRole.setPreferredSize(new Dimension(180, 34));
        JButton btnUpdateRole = Theme.createButton("Update Role", Theme.ACCENT_PRIMARY, Color.WHITE);
        btnUpdateRole.addActionListener(e -> updateSelectedUserRole());

        JButton btnDeleteUser = Theme.createButton("Delete Selected User", Theme.SEVERITY_CRITICAL, Color.WHITE);
        btnDeleteUser.addActionListener(e -> deleteSelectedUser());

        tableActions.add(lblChange);
        tableActions.add(cbUpdateRole);
        tableActions.add(btnUpdateRole);
        tableActions.add(btnDeleteUser);
        tablePanel.add(tableActions, BorderLayout.SOUTH);

        center.add(tablePanel, BorderLayout.CENTER);

        // Right Panel: Add New User Form
        JPanel addPanel = Theme.createCardPanel();
        addPanel.setPreferredSize(new Dimension(320, 0));
        addPanel.setLayout(new BoxLayout(addPanel, BoxLayout.Y_AXIS));

        JLabel lblAddTitle = new JLabel("CREATE NEW OPERATOR");
        lblAddTitle.setFont(Theme.FONT_HEADER);
        lblAddTitle.setForeground(Theme.ACCENT_TEAL_DARK);
        addPanel.add(lblAddTitle);
        addPanel.add(Box.createVerticalStrut(14));

        JLabel lblU = new JLabel("Username / ID: *");
        lblU.setFont(Theme.FONT_BODY_BOLD);
        lblU.setForeground(Theme.TEXT_PRIMARY);
        txtNewUsername = Theme.createTextField();
        txtNewUsername.setMaximumSize(new Dimension(300, 36));

        JLabel lblP = new JLabel("Password: *");
        lblP.setFont(Theme.FONT_BODY_BOLD);
        lblP.setForeground(Theme.TEXT_PRIMARY);
        txtNewPassword = Theme.createPasswordField();
        txtNewPassword.setMaximumSize(new Dimension(300, 36));

        JLabel lblR = new JLabel("System Role: *");
        lblR.setFont(Theme.FONT_BODY_BOLD);
        lblR.setForeground(Theme.TEXT_PRIMARY);
        cbNewRole = Theme.createComboBox(Theme.ROLES);
        cbNewRole.setMaximumSize(new Dimension(300, 36));

        JButton btnCreate = Theme.createButton("+ Create User Account", Theme.ACCENT_PRIMARY, Color.WHITE);
        btnCreate.setMaximumSize(new Dimension(300, 40));
        btnCreate.addActionListener(e -> createNewUser());

        addPanel.add(lblU);
        addPanel.add(Box.createVerticalStrut(4));
        addPanel.add(txtNewUsername);
        addPanel.add(Box.createVerticalStrut(12));
        addPanel.add(lblP);
        addPanel.add(Box.createVerticalStrut(4));
        addPanel.add(txtNewPassword);
        addPanel.add(Box.createVerticalStrut(12));
        addPanel.add(lblR);
        addPanel.add(Box.createVerticalStrut(4));
        addPanel.add(cbNewRole);
        addPanel.add(Box.createVerticalStrut(18));
        addPanel.add(btnCreate);

        addPanel.add(Box.createVerticalStrut(20));
        JLabel lblSecNote = new JLabel("<html><font color='#64748B'><b>Security Policy:</b><br>Passwords are hashed using PBKDF2 with HMAC-SHA256 and salted. Plaintext passwords are never stored.</font></html>");
        lblSecNote.setFont(Theme.FONT_SMALL);
        addPanel.add(lblSecNote);

        center.add(addPanel, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
    }

    public void refreshUsers() {
        if (userTableModel == null) return;
        userTableModel.setRowCount(0);
        List<User> list = incidentService.getAllUsers();
        for (User u : list) {
            userTableModel.addRow(new Object[]{
                    u.getUserId(),
                    u.getUsername(),
                    u.getRole()
            });
        }
    }

    private void createNewUser() {
        String username = txtNewUsername.getText().trim();
        String password = new String(txtNewPassword.getPassword()).trim();
        String role = (String) cbNewRole.getSelectedItem();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid username.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtNewUsername.requestFocus();
            return;
        }

        if (password.isEmpty() || password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters long.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtNewPassword.requestFocus();
            return;
        }

        boolean created = incidentService.createUser(username, password, role, currentUser);
        if (created) {
            JOptionPane.showMessageDialog(this, "User '" + username + "' created successfully with role: " + role, "User Created", JOptionPane.INFORMATION_MESSAGE);
            txtNewUsername.setText("");
            txtNewPassword.setText("");
            refreshUsers();
            if (onDataChangeCallback != null) onDataChangeCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create user. The username might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSelectedUserRole() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) userTableModel.getValueAt(row, 0);
        String username = (String) userTableModel.getValueAt(row, 1);
        String newRole = (String) cbUpdateRole.getSelectedItem();

        boolean updated = incidentService.updateUserRole(userId, newRole, currentUser);
        if (updated) {
            JOptionPane.showMessageDialog(this, "User '" + username + "' updated to role: " + newRole, "Role Updated", JOptionPane.INFORMATION_MESSAGE);
            refreshUsers();
            if (onDataChangeCallback != null) onDataChangeCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update role.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) userTableModel.getValueAt(row, 0);
        String username = (String) userTableModel.getValueAt(row, 1);

        if (userId == currentUser.getUserId() || username.equalsIgnoreCase(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "Operation Denied: You cannot delete your own currently logged-in Administrator account.", "Action Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete user '" + username + "' (ID: #" + userId + ")?\nThis action will be recorded in the security audit logs.", 
                "Confirm User Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = incidentService.deleteUser(userId, currentUser);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "User '" + username + "' successfully deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshUsers();
                if (onDataChangeCallback != null) onDataChangeCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

