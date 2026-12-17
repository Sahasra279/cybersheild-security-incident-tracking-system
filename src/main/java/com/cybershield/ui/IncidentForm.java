package com.cybershield.ui;

import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modal dialog form for creating or updating a Security Incident.
 * Enforces input validation: non-empty title, non-empty description, and valid selections.
 */
public class IncidentForm extends JDialog {

    private final IncidentService incidentService;
    private final User currentUser;
    private final Incident incidentToEdit;
    private final Runnable onSuccessCallback;

    private JTextField txtTitle;
    private JComboBox<String> cbCategory;
    private JComboBox<String> cbSeverity;
    private JComboBox<String> cbStatus;
    private JTextField txtReportedBy;
    private JComboBox<String> cbAssignedTo;
    private JTextField txtReportedDate;
    private JTextArea taDescription;
    private JTextArea taResolution;

    public IncidentForm(Window parent, IncidentService incidentService, User currentUser, 
                        Incident incidentToEdit, Runnable onSuccessCallback) {
        super(parent, incidentToEdit == null ? "REPORT NEW SECURITY INCIDENT" : "EDIT INCIDENT #" + incidentToEdit.getIncidentId(), ModalityType.APPLICATION_MODAL);
        this.incidentService = incidentService;
        this.currentUser = currentUser;
        this.incidentToEdit = incidentToEdit;
        this.onSuccessCallback = onSuccessCallback;

        initComponents();
        if (incidentToEdit != null) {
            populateFields(incidentToEdit);
        }
    }

    private void initComponents() {
        setSize(720, 750);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        getContentPane().setBackground(Theme.BG_DARK);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(Theme.BG_DARK);
        mainPanel.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(incidentToEdit == null ? "REPORT SECURITY INCIDENT" : "UPDATE INCIDENT #" + incidentToEdit.getIncidentId());
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.ACCENT_CYAN);

        JLabel lblSubtitle = new JLabel("Log threat indicators, severity metrics, and mitigation actions into SOC records.");
        lblSubtitle.setFont(Theme.FONT_SUBTITLE);
        lblSubtitle.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Fields in GridBagLayout
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Row 0: Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Incident Title: *"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weightx = 1.0;
        txtTitle = Theme.createTextField();
        formPanel.add(txtTitle, gbc);

        // Row 1: Category & Severity
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Category: *"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5;
        cbCategory = Theme.createComboBox(Theme.CATEGORIES);
        formPanel.add(cbCategory, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Severity Level: *"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5;
        cbSeverity = Theme.createComboBox(Theme.SEVERITIES);
        formPanel.add(cbSeverity, gbc);

        // Row 2: Status & Reported By
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Incident Status: *"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.5;
        cbStatus = Theme.createComboBox(Theme.STATUSES);
        formPanel.add(cbStatus, gbc);

        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Reported By:"), gbc);
        gbc.gridx = 3; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.5;
        txtReportedBy = Theme.createTextField();
        txtReportedBy.setText(currentUser != null ? currentUser.getUsername() : "analyst");
        formPanel.add(txtReportedBy, gbc);

        // Row 3: Assigned To & Date Reported
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Assigned To:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.5;

        // Populate analyst choices
        java.util.List<User> userList = incidentService.getAllUsers();
        java.util.List<String> analystNames = new java.util.ArrayList<>();
        analystNames.add("unassigned");
        for (User u : userList) {
            analystNames.add(u.getUsername());
        }
        cbAssignedTo = Theme.createComboBox(analystNames.toArray(new String[0]));
        cbAssignedTo.setSelectedItem("analyst");
        formPanel.add(cbAssignedTo, gbc);

        gbc.gridx = 2; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Date Reported:"), gbc);
        gbc.gridx = 3; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.5;
        txtReportedDate = Theme.createTextField();
        txtReportedDate.setEditable(false);
        txtReportedDate.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        formPanel.add(txtReportedDate, gbc);

        // Row 4: Description (Mandatory)
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1; gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createLabel("Description: *"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 3; gbc.weightx = 1.0;
        taDescription = new JTextArea(4, 30);
        taDescription.setBackground(Theme.BG_CARD);
        taDescription.setForeground(Theme.TEXT_PRIMARY);
        taDescription.setCaretColor(Theme.ACCENT_SKY);
        taDescription.setFont(Theme.FONT_BODY);
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        taDescription.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane spDesc = new JScrollPane(taDescription);
        spDesc.setBorder(Theme.createInputBorder());
        formPanel.add(spDesc, gbc);

        // Row 5: Resolution Notes
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1; gbc.weightx = 0.0;
        formPanel.add(createLabel("Resolution Notes:"), gbc);
        gbc.gridx = 1; gbc.gridy = 5; gbc.gridwidth = 3; gbc.weightx = 1.0;
        taResolution = new JTextArea(3, 30);
        taResolution.setBackground(Theme.BG_CARD);
        taResolution.setForeground(Theme.TEXT_PRIMARY);
        taResolution.setCaretColor(Theme.ACCENT_SKY);
        taResolution.setFont(Theme.FONT_BODY);
        taResolution.setLineWrap(true);
        taResolution.setWrapStyleWord(true);
        taResolution.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane spRes = new JScrollPane(taResolution);
        spRes.setBorder(Theme.createInputBorder());
        formPanel.add(spRes, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Footer buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);

        JButton btnCancel = Theme.createButton("Cancel", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = Theme.createButton(incidentToEdit == null ? "Record Incident" : "Save Changes", 
                                             Theme.ACCENT_PRIMARY, Color.WHITE);
        btnSave.addActionListener(e -> saveIncident());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private void populateFields(Incident inc) {
        txtTitle.setText(inc.getTitle());
        cbCategory.setSelectedItem(inc.getCategory());
        cbSeverity.setSelectedItem(inc.getSeverity());
        cbStatus.setSelectedItem(inc.getStatus());
        txtReportedBy.setText(inc.getReportedBy());
        cbAssignedTo.setSelectedItem(inc.getAssignedTo());
        txtReportedDate.setText(inc.getReportedDate());
        taDescription.setText(inc.getDescription());
        taResolution.setText(inc.getResolutionNotes());
    }

    private void saveIncident() {
        String title = txtTitle.getText().trim();
        String description = taDescription.getText().trim();

        // Validation (Requirement 12: Do not allow empty titles or descriptions)
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Validation Error: Incident Title is mandatory and cannot be empty.", 
                    "Input Required", JOptionPane.WARNING_MESSAGE);
            txtTitle.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Validation Error: Incident Description is mandatory and cannot be empty.", 
                    "Input Required", JOptionPane.WARNING_MESSAGE);
            taDescription.requestFocus();
            return;
        }

        String category = (String) cbCategory.getSelectedItem();
        String severity = (String) cbSeverity.getSelectedItem();
        String status = (String) cbStatus.getSelectedItem();
        String reportedBy = txtReportedBy.getText().trim();
        String assignedTo = (String) cbAssignedTo.getSelectedItem();
        String resolution = taResolution.getText().trim();

        if (incidentToEdit == null) {
            // Create New Incident
            Incident incident = new Incident(title, description, category, severity, status, 
                                             reportedBy, assignedTo, null, null, 
                                             "[Initial Triage]: Incident registered by " + (currentUser != null ? currentUser.getUsername() : "system") + ".", 
                                             resolution);
            boolean success = incidentService.reportIncident(incident, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, 
                        "Incident #" + incident.getIncidentId() + " successfully recorded and dispatched to SOC queue!", 
                        "Incident Logged", JOptionPane.INFORMATION_MESSAGE);
                if (onSuccessCallback != null) onSuccessCallback.run();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save incident to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Update Existing Incident
            // Check permission
            if (!incidentService.canEditIncident(currentUser, incidentToEdit)) {
                JOptionPane.showMessageDialog(this, 
                        "Access Denied: You are not authorized to edit this incident.\nOnly Administrators or the assigned analyst may modify this record.", 
                        "Permission Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            incidentToEdit.setTitle(title);
            incidentToEdit.setCategory(category);
            incidentToEdit.setSeverity(severity);
            incidentToEdit.setStatus(status);
            incidentToEdit.setReportedBy(reportedBy);
            incidentToEdit.setAssignedTo(assignedTo);
            incidentToEdit.setDescription(description);
            incidentToEdit.setResolutionNotes(resolution);

            boolean success = incidentService.updateIncident(incidentToEdit, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, 
                        "Incident #" + incidentToEdit.getIncidentId() + " updated successfully. Last modified date refreshed.", 
                        "Incident Updated", JOptionPane.INFORMATION_MESSAGE);
                if (onSuccessCallback != null) onSuccessCallback.run();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update incident.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
