package com.cybershield.ui;

import com.cybershield.models.ActivityLog;
import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Dedicated Incident Details and Investigation Module Frame (Requirement 6).
 * Enforces role-based permissions: Security Analysts can investigate and edit
 * incidents assigned to them, while other analysts view in read-only mode.
 */
public class IncidentFrame extends JFrame {

    private final IncidentService incidentService;
    private final User currentUser;
    private Incident incident;
    private final Runnable onUpdateCallback;

    private JTextArea taInvNotes;
    private JTextField txtNewNote;
    private JComboBox<String> cbQuickStatus;
    private JTextArea taResolution;
    private JLabel lblStatusBadge;
    private JLabel lblSeverityBadge;
    private JLabel lblLastModified;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    private JButton btnAddNote;
    private JButton btnUpdateStatus;
    private JButton btnSaveRes;
    private JButton btnEdit;

    public IncidentFrame(Incident incident, IncidentService incidentService, User currentUser, Runnable onUpdateCallback) {
        super("CYBERSHIELD SOC // INCIDENT INVESTIGATION DOSSIER #" + (incident != null ? incident.getIncidentId() : ""));
        this.incident = incident;
        this.incidentService = incidentService;
        this.currentUser = currentUser;
        this.onUpdateCallback = onUpdateCallback;

        initComponents();
        loadIncidentHistory();
        applyPermissionRestrictions();
    }

    private void initComponents() {
        setSize(920, 840);
        setMinimumSize(new Dimension(840, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_DARK);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBackground(Theme.BG_DARK);
        mainPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("INCIDENT INVESTIGATION DOSSIER: #" + incident.getIncidentId());
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.ACCENT_CYAN);

        JLabel lblSub = new JLabel("Title: " + incident.getTitle() + " | Category: " + incident.getCategory());
        lblSub.setFont(Theme.FONT_SUBTITLE);
        lblSub.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSub, BorderLayout.SOUTH);

        // Access Notice Banner if user is not authorized to edit
        boolean canEdit = incidentService.canEditIncident(currentUser, incident);
        if (!canEdit) {
            JPanel notice = new JPanel(new BorderLayout());
            notice.setBackground(Theme.SEVERITY_MEDIUM_BG);
            notice.setBorder(new CompoundBorder(
                    BorderFactory.createLineBorder(Theme.SEVERITY_MEDIUM, 1),
                    new EmptyBorder(8, 14, 8, 14)));
            JLabel lblNotice = new JLabel("READ-ONLY MODE: This threat is assigned to analyst '" + incident.getAssignedTo() + "'. You can inspect all findings, but only the assigned analyst or Administrator may make modifications.");
            lblNotice.setFont(Theme.FONT_BODY_BOLD);
            lblNotice.setForeground(Theme.SEVERITY_MEDIUM);
            notice.add(lblNotice, BorderLayout.CENTER);
            headerPanel.add(notice, BorderLayout.AFTER_LAST_LINE);
        }

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center: Tabbed Investigation View
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(Theme.TEXT_PRIMARY);
        tabbedPane.setFont(Theme.FONT_BODY_BOLD);

        tabbedPane.addTab("Investigation Console", createInvestigationPanel());
        tabbedPane.addTab("Incident Audit Trail & History", createHistoryPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Bottom Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);

        JButton btnClose = Theme.createButton("Close", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnClose.addActionListener(e -> dispose());

        btnEdit = Theme.createButton("Edit All Fields", Theme.ACCENT_PRIMARY, Color.WHITE);
        btnEdit.addActionListener(e -> {
            if (!incidentService.canEditIncident(currentUser, incident)) {
                JOptionPane.showMessageDialog(this, 
                        "Permission Error: Only Administrators or the assigned analyst ('" + incident.getAssignedTo() + "') can edit this incident.", 
                        "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new IncidentForm(this, incidentService, currentUser, incident, () -> {
                Incident updated = incidentService.getIncidentById(incident.getIncidentId());
                if (updated != null) {
                    this.incident = updated;
                    refreshDisplay();
                }
                if (onUpdateCallback != null) onUpdateCallback.run();
            }).setVisible(true);
        });

        actions.add(btnClose);
        actions.add(btnEdit);
        mainPanel.add(actions, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createInvestigationPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top Attributes Card
        JPanel topCard = Theme.createCardPanel();
        topCard.setLayout(new GridLayout(3, 2, 16, 8));

        topCard.add(createDetailItem("Assigned Analyst:", incident.getAssignedTo()));
        topCard.add(createDetailItem("Reported By:", incident.getReportedBy()));

        lblSeverityBadge = new JLabel(incident.getSeverity());
        lblSeverityBadge.setFont(Theme.FONT_BODY_BOLD);
        lblSeverityBadge.setForeground(Theme.getSeverityColor(incident.getSeverity()));
        JPanel pSev = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pSev.setOpaque(false);
        JLabel lSev = new JLabel("Current Severity:  ");
        lSev.setFont(Theme.FONT_BODY_BOLD);
        lSev.setForeground(Theme.TEXT_MUTED);
        pSev.add(lSev);
        pSev.add(lblSeverityBadge);
        topCard.add(pSev);

        lblStatusBadge = new JLabel(incident.getStatus());
        lblStatusBadge.setFont(Theme.FONT_BODY_BOLD);
        lblStatusBadge.setForeground(Theme.getStatusColor(incident.getStatus()));
        JPanel pStat = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pStat.setOpaque(false);
        JLabel lStat = new JLabel("Current Status:  ");
        lStat.setFont(Theme.FONT_BODY_BOLD);
        lStat.setForeground(Theme.TEXT_MUTED);
        pStat.add(lStat);
        pStat.add(lblStatusBadge);
        topCard.add(pStat);

        topCard.add(createDetailItem("Date Reported:", incident.getReportedDate()));
        lblLastModified = new JLabel(incident.getUpdatedDate() != null ? incident.getUpdatedDate() : "—");
        lblLastModified.setFont(Theme.FONT_BODY);
        lblLastModified.setForeground(Theme.TEXT_PRIMARY);
        JPanel pMod = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pMod.setOpaque(false);
        JLabel lMod = new JLabel("Last Modified:  ");
        lMod.setFont(Theme.FONT_BODY_BOLD);
        lMod.setForeground(Theme.TEXT_MUTED);
        pMod.add(lMod);
        pMod.add(lblLastModified);
        topCard.add(pMod);

        panel.add(topCard, BorderLayout.NORTH);

        // Center: Investigation Notes & Description
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setOpaque(false);

        // Left Column: Description & Resolution
        JPanel leftCol = Theme.createCardPanel();
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));

        JLabel lblDesc = new JLabel("Threat Indicator & Description:");
        lblDesc.setFont(Theme.FONT_BODY_BOLD);
        lblDesc.setForeground(Theme.ACCENT_SKY);
        leftCol.add(lblDesc);
        leftCol.add(Box.createVerticalStrut(6));

        JTextArea taDesc = new JTextArea(incident.getDescription());
        taDesc.setEditable(false);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);
        taDesc.setBackground(Theme.BG_PANEL);
        taDesc.setForeground(Theme.TEXT_PRIMARY);
        taDesc.setFont(Theme.FONT_BODY);
        taDesc.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane spDesc = new JScrollPane(taDesc);
        spDesc.setBorder(Theme.createInputBorder());
        leftCol.add(spDesc);
        leftCol.add(Box.createVerticalStrut(12));

        JLabel lblRes = new JLabel("Mitigation & Resolution Notes:");
        lblRes.setFont(Theme.FONT_BODY_BOLD);
        lblRes.setForeground(Theme.STATUS_RESOLVED);
        leftCol.add(lblRes);
        leftCol.add(Box.createVerticalStrut(6));

        taResolution = new JTextArea(incident.getResolutionNotes() != null ? incident.getResolutionNotes() : "");
        taResolution.setLineWrap(true);
        taResolution.setWrapStyleWord(true);
        taResolution.setBackground(Theme.BG_PANEL);
        taResolution.setForeground(Theme.TEXT_PRIMARY);
        taResolution.setFont(Theme.FONT_BODY);
        taResolution.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane spRes = new JScrollPane(taResolution);
        spRes.setBorder(Theme.createInputBorder());
        leftCol.add(spRes);
        leftCol.add(Box.createVerticalStrut(8));

        btnSaveRes = Theme.createButton("Save Resolution Notes", Theme.STATUS_RESOLVED, Color.WHITE);
        btnSaveRes.addActionListener(e -> saveResolutionNotes());
        leftCol.add(btnSaveRes);

        center.add(leftCol);

        // Right Column: Investigation Log & Quick Status Update
        JPanel rightCol = Theme.createCardPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        JLabel lblNotes = new JLabel("Investigation Findings Log:");
        lblNotes.setFont(Theme.FONT_BODY_BOLD);
        lblNotes.setForeground(Theme.ACCENT_CYAN);
        rightCol.add(lblNotes);
        rightCol.add(Box.createVerticalStrut(6));

        taInvNotes = new JTextArea(incident.getInvestigationNotes() != null ? incident.getInvestigationNotes() : "");
        taInvNotes.setEditable(false);
        taInvNotes.setLineWrap(true);
        taInvNotes.setWrapStyleWord(true);
        taInvNotes.setBackground(Theme.BG_PANEL);
        taInvNotes.setForeground(Theme.TEXT_PRIMARY);
        taInvNotes.setFont(Theme.FONT_MONO);
        taInvNotes.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane spInv = new JScrollPane(taInvNotes);
        spInv.setBorder(Theme.createInputBorder());
        rightCol.add(spInv);
        rightCol.add(Box.createVerticalStrut(8));

        // Add Note Input Bar
        JPanel addNoteBar = new JPanel(new BorderLayout(8, 0));
        addNoteBar.setOpaque(false);
        txtNewNote = Theme.createTextField();
        txtNewNote.setToolTipText("Enter new investigation findings or actions taken...");
        btnAddNote = Theme.createButton("Add Note", Theme.ACCENT_BLUE, Color.WHITE);
        btnAddNote.addActionListener(e -> addInvestigationNote());

        addNoteBar.add(txtNewNote, BorderLayout.CENTER);
        addNoteBar.add(btnAddNote, BorderLayout.EAST);
        rightCol.add(addNoteBar);
        rightCol.add(Box.createVerticalStrut(12));

        // Quick Status Transition Bar
        JPanel statusChangeBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statusChangeBar.setOpaque(false);
        JLabel lblQuick = new JLabel("Transition Status:");
        lblQuick.setFont(Theme.FONT_BODY_BOLD);
        lblQuick.setForeground(Theme.TEXT_PRIMARY);

        cbQuickStatus = Theme.createComboBox(Theme.STATUSES);
        cbQuickStatus.setPreferredSize(new Dimension(160, 34));
        cbQuickStatus.setSelectedItem(incident.getStatus());

        btnUpdateStatus = Theme.createButton("Update Status", Theme.ACCENT_PRIMARY, Color.WHITE);
        btnUpdateStatus.addActionListener(e -> updateStatus());

        statusChangeBar.add(lblQuick);
        statusChangeBar.add(cbQuickStatus);
        statusChangeBar.add(btnUpdateStatus);
        rightCol.add(statusChangeBar);

        center.add(rightCol);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("CHRONOLOGICAL INCIDENT AUDIT TRAIL");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.ACCENT_CYAN);
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"Log ID", "Timestamp", "Operator", "Action Taken"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyTableModel);
        Theme.applyTableTheme(historyTable);

        JScrollPane sp = new JScrollPane(historyTable);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDetailItem(String label, String value) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(label + "  ");
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.TEXT_MUTED);

        JLabel v = new JLabel(value != null && !value.isEmpty() ? value : "—");
        v.setFont(Theme.FONT_BODY);
        v.setForeground(Theme.TEXT_PRIMARY);

        p.add(l);
        p.add(v);
        return p;
    }

    private void applyPermissionRestrictions() {
        boolean canEdit = incidentService.canEditIncident(currentUser, incident);
        if (!canEdit) {
            btnAddNote.setEnabled(false);
            txtNewNote.setEnabled(false);
            btnUpdateStatus.setEnabled(false);
            cbQuickStatus.setEnabled(false);
            btnSaveRes.setEnabled(false);
            taResolution.setEditable(false);
            btnEdit.setEnabled(false);
        }
    }

    private void addInvestigationNote() {
        if (!incidentService.canEditIncident(currentUser, incident)) {
            JOptionPane.showMessageDialog(this, "Permission Denied: You cannot add notes to an incident assigned to another analyst.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String note = txtNewNote.getText().trim();
        if (note.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an investigation note to append.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = incidentService.addInvestigationNote(incident.getIncidentId(), note, currentUser);
        if (success) {
            txtNewNote.setText("");
            Incident refreshed = incidentService.getIncidentById(incident.getIncidentId());
            if (refreshed != null) {
                this.incident = refreshed;
                refreshDisplay();
            }
            loadIncidentHistory();
            if (onUpdateCallback != null) onUpdateCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to record investigation note.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus() {
        if (!incidentService.canEditIncident(currentUser, incident)) {
            JOptionPane.showMessageDialog(this, "Permission Denied: You cannot update status on an incident assigned to another analyst.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String newStatus = (String) cbQuickStatus.getSelectedItem();
        if (newStatus.equals(incident.getStatus())) {
            JOptionPane.showMessageDialog(this, "Incident is already in status: " + newStatus, "No Change", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        boolean success = incidentService.updateIncidentStatus(incident.getIncidentId(), newStatus, currentUser);
        if (success) {
            JOptionPane.showMessageDialog(this, "Incident status updated to: " + newStatus, "Status Updated", JOptionPane.INFORMATION_MESSAGE);
            Incident refreshed = incidentService.getIncidentById(incident.getIncidentId());
            if (refreshed != null) {
                this.incident = refreshed;
                refreshDisplay();
            }
            loadIncidentHistory();
            if (onUpdateCallback != null) onUpdateCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update incident status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveResolutionNotes() {
        if (!incidentService.canEditIncident(currentUser, incident)) {
            JOptionPane.showMessageDialog(this, "Permission Denied: You cannot update resolution notes on an incident assigned to another analyst.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String res = taResolution.getText().trim();
        incident.setResolutionNotes(res);
        boolean success = incidentService.updateIncident(incident, currentUser);
        if (success) {
            JOptionPane.showMessageDialog(this, "Resolution notes saved successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
            Incident refreshed = incidentService.getIncidentById(incident.getIncidentId());
            if (refreshed != null) {
                this.incident = refreshed;
                refreshDisplay();
            }
            loadIncidentHistory();
            if (onUpdateCallback != null) onUpdateCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update resolution notes.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadIncidentHistory() {
        if (historyTableModel == null) return;
        historyTableModel.setRowCount(0);
        List<ActivityLog> logs = incidentService.getLogsForIncident(incident.getIncidentId());
        for (ActivityLog l : logs) {
            historyTableModel.addRow(new Object[]{
                    l.getLogId(),
                    l.getTimestamp(),
                    l.getUsername() != null ? l.getUsername() : ("User #" + l.getUserId()),
                    l.getAction()
            });
        }
    }

    private void refreshDisplay() {
        lblSeverityBadge.setText(incident.getSeverity());
        lblSeverityBadge.setForeground(Theme.getSeverityColor(incident.getSeverity()));

        lblStatusBadge.setText(incident.getStatus());
        lblStatusBadge.setForeground(Theme.getStatusColor(incident.getStatus()));

        lblLastModified.setText(incident.getUpdatedDate() != null ? incident.getUpdatedDate() : "—");
        taInvNotes.setText(incident.getInvestigationNotes() != null ? incident.getInvestigationNotes() : "");
        taResolution.setText(incident.getResolutionNotes() != null ? incident.getResolutionNotes() : "");
        cbQuickStatus.setSelectedItem(incident.getStatus());
    }
}
