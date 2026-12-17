package com.cybershield.ui;

import com.cybershield.models.ActivityLog;
import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Main Security Operations Center (SOC) Administrator Dashboard Frame (Requirement 2.A).
 * Provides organization-wide threat monitoring, complete incident management,
 * analyst task delegation, user administration, and compliance audit reporting.
 */
public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final IncidentService incidentService;

    // Layout cards
    private CardLayout cardLayout;
    private JPanel contentCards;

    // Stat card labels
    private JLabel lblTotalCount;
    private JLabel lblOpenCount;
    private JLabel lblCriticalCount;
    private JLabel lblResolvedCount;

    // Distribution panels in Overview
    private JPanel sevDistPanel;
    private JPanel statDistPanel;

    // Tables
    private JTable recentTable;
    private DefaultTableModel recentTableModel;
    private JTable incidentTable;
    private DefaultTableModel incidentTableModel;
    private JTable logTable;
    private DefaultTableModel logTableModel;

    // Filters (Requirement 5)
    private JTextField txtSearch;
    private JComboBox<String> cbFilterCategory;
    private JComboBox<String> cbFilterSeverity;
    private JComboBox<String> cbFilterStatus;

    // Sub-panels
    private ReportsPanel reportsPanel;
    private UserManagementPanel userManagementPanel;

    // Clock
    private JLabel lblClock;

    public DashboardFrame(User currentUser) {
        super("CYBERSHIELD // SOC EXECUTIVE CONSOLE [ADMINISTRATOR] — " + currentUser.getUsername());
        this.currentUser = currentUser;
        this.incidentService = new IncidentService();

        // Record User Login in Audit Logs
        incidentService.logUserLogin(currentUser);

        initComponents();
        refreshAllData();
        startClock();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 840);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);

        setLayout(new BorderLayout());

        // Header & Sidebar
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createSidebarPanel(), BorderLayout.WEST);

        // Center Content Area (CardLayout)
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(Theme.BG_DARK);

        reportsPanel = new ReportsPanel(incidentService, currentUser);
        userManagementPanel = new UserManagementPanel(incidentService, currentUser, this::refreshAllData);

        contentCards.add(createOverviewPanel(), "OVERVIEW");
        contentCards.add(createIncidentManagementPanel(), "INCIDENTS");
        contentCards.add(createActivityLogPanel(), "LOGS");
        contentCards.add(reportsPanel, "REPORTS");
        contentCards.add(userManagementPanel, "USERS");

        add(contentCards, BorderLayout.CENTER);
    }

    /**
     * Top SOC Status & Identity Bar
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER_SUBTLE));
        header.setPreferredSize(new Dimension(100, 64));

        // Brand & Icon
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Theme.drawShieldIcon(g2, 16, 14, 34);
            }
        };
        brandPanel.setOpaque(false);
        brandPanel.setPreferredSize(new Dimension(440, 64));

        JLabel lblTitle = new JLabel("       CYBERSHIELD");
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);

        JLabel lblTag = new JLabel("       SOC EXECUTIVE CONSOLE // FULL ADMINISTRATIVE ACCESS");
        lblTag.setFont(Theme.FONT_SMALL);
        lblTag.setForeground(Theme.ACCENT_TEAL_DARK);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 0));
        titleStack.setOpaque(false);
        titleStack.add(lblTitle);
        titleStack.add(lblTag);

        brandPanel.add(titleStack);
        header.add(brandPanel, BorderLayout.WEST);

        // Center: Threat Status Badge
        JPanel centerBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 16));
        centerBadge.setOpaque(false);

        JLabel defconBadge = new JLabel(" ROLE: ADMINISTRATOR // FULL SYSTEM CONTROL ");
        defconBadge.setFont(Theme.FONT_BODY_BOLD);
        defconBadge.setForeground(Theme.ACCENT_TEAL_DARK);
        defconBadge.setBackground(Theme.ACCENT_TEAL_LIGHT);
        defconBadge.setOpaque(true);
        defconBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_TEAL, 1, true),
                new EmptyBorder(4, 12, 4, 12)));
        centerBadge.add(defconBadge);

        header.add(centerBadge, BorderLayout.CENTER);

        // Right: Operator info, Clock, Logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 14));
        userPanel.setOpaque(false);

        lblClock = new JLabel("00:00:00 UTC");
        lblClock.setFont(Theme.FONT_MONO);
        lblClock.setForeground(Theme.TEXT_MUTED);

        JLabel lblUser = new JLabel("Admin: " + currentUser.getUsername());
        lblUser.setFont(Theme.FONT_BODY_BOLD);
        lblUser.setForeground(Theme.ACCENT_TEAL_DARK);

        JButton btnLogout = Theme.createButton("Logout", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnLogout.addActionListener(e -> logout());

        userPanel.add(lblClock);
        userPanel.add(new JSeparator(SwingConstants.VERTICAL));
        userPanel.add(lblUser);
        userPanel.add(btnLogout);

        header.add(userPanel, BorderLayout.EAST);
        return header;
    }

    /**
     * Left Sidebar Navigation for Administrator
     */
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, Theme.BORDER_SUBTLE));

        sidebar.add(Box.createVerticalStrut(20));

        JLabel navTitle = new JLabel("  ADMIN CONSOLE");
        navTitle.setFont(Theme.FONT_SMALL);
        navTitle.setForeground(Theme.TEXT_DIM);
        sidebar.add(navTitle);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createNavButton("Overview Dashboard", "OVERVIEW"));
        sidebar.add(createNavButton("Incident Directory", "INCIDENTS"));
        sidebar.add(createNavButton("+ Quick Add Threat", "NEW_INCIDENT"));
        sidebar.add(createNavButton("Activity Audit Logs", "LOGS"));
        sidebar.add(createNavButton("Reports & Analytics", "REPORTS"));
        sidebar.add(createNavButton("User Management", "USERS"));

        sidebar.add(Box.createVerticalGlue());

        // Quick System Status panel at bottom of sidebar
        JPanel statusBox = new JPanel();
        statusBox.setLayout(new BoxLayout(statusBox, BoxLayout.Y_AXIS));
        statusBox.setOpaque(false);
        statusBox.setBorder(new EmptyBorder(12, 16, 16, 16));

        JLabel lblDbStatus = new JLabel("Database: SQLite Active");
        lblDbStatus.setFont(Theme.FONT_SMALL);
        lblDbStatus.setForeground(Theme.STATUS_RESOLVED);

        JLabel lblRoleBadge = new JLabel("Tier: Enterprise Level 3");
        lblRoleBadge.setFont(Theme.FONT_SMALL);
        lblRoleBadge.setForeground(Theme.ACCENT_CYAN);

        statusBox.add(lblDbStatus);
        statusBox.add(Box.createVerticalStrut(4));
        statusBox.add(lblRoleBadge);
        sidebar.add(statusBox);

        return sidebar;
    }

    private JButton createNavButton(String text, String targetCard) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(210, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.TEXT_PRIMARY);
        btn.setBackground(Theme.BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(Theme.BG_CARD);
                btn.setContentAreaFilled(true);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Theme.BG_SIDEBAR);
                btn.setContentAreaFilled(false);
            }
        });

        btn.addActionListener(e -> {
            if ("NEW_INCIDENT".equals(targetCard)) {
                openNewIncidentDialog();
            } else {
                cardLayout.show(contentCards, targetCard);
                refreshAllData();
            }
        });

        return btn;
    }

    /**
     * Card 1: Overview Dashboard Panel
     */
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Row: 4 Metric KPI Cards (Total, Open, Critical, Resolved)
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 110));

        lblTotalCount = new JLabel("0", SwingConstants.CENTER);
        lblOpenCount = new JLabel("0", SwingConstants.CENTER);
        lblCriticalCount = new JLabel("0", SwingConstants.CENTER);
        lblResolvedCount = new JLabel("0", SwingConstants.CENTER);

        statsPanel.add(createMetricCard("TOTAL INCIDENTS", lblTotalCount, Theme.ACCENT_CYAN));
        statsPanel.add(createMetricCard("ACTIVE / OPEN", lblOpenCount, Theme.STATUS_INVESTIGATION));
        statsPanel.add(createMetricCard("CRITICAL THREATS", lblCriticalCount, Theme.SEVERITY_CRITICAL));
        statsPanel.add(createMetricCard("RESOLVED / MITIGATED", lblResolvedCount, Theme.STATUS_RESOLVED));

        panel.add(statsPanel, BorderLayout.NORTH);

        // Center: Split with Recent Incidents and Distribution summaries
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        // Distributions Row (Severity and Status Distributions)
        JPanel distRow = new JPanel(new GridLayout(1, 2, 16, 0));
        distRow.setOpaque(false);
        distRow.setPreferredSize(new Dimension(0, 150));

        sevDistPanel = Theme.createCardPanel();
        sevDistPanel.setLayout(new BoxLayout(sevDistPanel, BoxLayout.Y_AXIS));

        statDistPanel = Theme.createCardPanel();
        statDistPanel.setLayout(new BoxLayout(statDistPanel, BoxLayout.Y_AXIS));

        distRow.add(sevDistPanel);
        distRow.add(statDistPanel);
        center.add(distRow, BorderLayout.NORTH);

        // Recent Incidents Section
        JPanel recentSection = new JPanel(new BorderLayout(0, 8));
        recentSection.setOpaque(false);

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel lblRecent = new JLabel("ORGANIZATION RECENT INCIDENTS (Double-click to investigate)");
        lblRecent.setFont(Theme.FONT_HEADER);
        lblRecent.setForeground(Theme.TEXT_PRIMARY);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setOpaque(false);

        JButton btnReport = Theme.createButton("+ Report Threat", Theme.ACCENT_BLUE, Color.WHITE);
        btnReport.addActionListener(e -> openNewIncidentDialog());

        JButton btnRefresh = Theme.createButton("Refresh", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> refreshAllData());

        actionBtns.add(btnReport);
        actionBtns.add(btnRefresh);

        tableHeader.add(lblRecent, BorderLayout.WEST);
        tableHeader.add(actionBtns, BorderLayout.EAST);
        recentSection.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"ID", "Title", "Category", "Severity", "Status", "Reported By", "Assigned To", "Date Reported"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentTable = new JTable(recentTableModel);
        Theme.applyTableTheme(recentTable);

        recentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && recentTable.getSelectedRow() != -1) {
                    openSelectedIncident(recentTable, recentTableModel);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        recentSection.add(scrollPane, BorderLayout.CENTER);

        center.add(recentSection, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(accentColor);
                g2.fillRect(0, 0, 5, getHeight());
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.FONT_SMALL);
        lblTitle.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(Theme.FONT_STAT_VAL);
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Card 2: Incident Directory Panel with Assignment & Full CRUD
     */
    private JPanel createIncidentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Filter Bar
        JPanel filterBar = Theme.createCardPanel();
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));

        JLabel lblSearch = new JLabel("Search (ID/Title):");
        lblSearch.setFont(Theme.FONT_BODY_BOLD);
        lblSearch.setForeground(Theme.TEXT_PRIMARY);

        txtSearch = Theme.createTextField();
        txtSearch.setPreferredSize(new Dimension(170, 32));
        txtSearch.addActionListener(e -> applyIncidentFilter());

        JButton btnSearch = Theme.createButton("Search", Theme.ACCENT_BLUE, Color.WHITE);
        btnSearch.addActionListener(e -> applyIncidentFilter());

        String[] catFilterItems = new String[Theme.CATEGORIES.length + 1];
        catFilterItems[0] = "All";
        System.arraycopy(Theme.CATEGORIES, 0, catFilterItems, 1, Theme.CATEGORIES.length);
        cbFilterCategory = Theme.createComboBox(catFilterItems);
        cbFilterCategory.addActionListener(e -> applyIncidentFilter());

        String[] sevFilterItems = {"All", "Critical", "High", "Medium", "Low"};
        cbFilterSeverity = Theme.createComboBox(sevFilterItems);
        cbFilterSeverity.addActionListener(e -> applyIncidentFilter());

        String[] statFilterItems = new String[Theme.STATUSES.length + 1];
        statFilterItems[0] = "All";
        System.arraycopy(Theme.STATUSES, 0, statFilterItems, 1, Theme.STATUSES.length);
        cbFilterStatus = Theme.createComboBox(statFilterItems);
        cbFilterStatus.addActionListener(e -> applyIncidentFilter());

        cbFilterCategory.setPreferredSize(new Dimension(160, 34));
        cbFilterSeverity.setPreferredSize(new Dimension(110, 34));
        cbFilterStatus.setPreferredSize(new Dimension(140, 34));

        JButton btnClearFilters = Theme.createButton("Clear Filters", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnClearFilters.addActionListener(e -> {
            txtSearch.setText("");
            cbFilterCategory.setSelectedIndex(0);
            cbFilterSeverity.setSelectedIndex(0);
            cbFilterStatus.setSelectedIndex(0);
            refreshIncidentTable();
        });

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(Theme.FONT_BODY_BOLD);
        lblCat.setForeground(Theme.TEXT_PRIMARY);

        JLabel lblSev = new JLabel("Severity:");
        lblSev.setFont(Theme.FONT_BODY_BOLD);
        lblSev.setForeground(Theme.TEXT_PRIMARY);

        JLabel lblStat = new JLabel("Status:");
        lblStat.setFont(Theme.FONT_BODY_BOLD);
        lblStat.setForeground(Theme.TEXT_PRIMARY);

        filterBar.add(lblSearch);
        filterBar.add(txtSearch);
        filterBar.add(btnSearch);
        filterBar.add(lblCat);
        filterBar.add(cbFilterCategory);
        filterBar.add(lblSev);
        filterBar.add(cbFilterSeverity);
        filterBar.add(lblStat);
        filterBar.add(cbFilterStatus);
        filterBar.add(btnClearFilters);

        panel.add(filterBar, BorderLayout.NORTH);

        // Center Table
        String[] cols = {"ID", "Title", "Category", "Severity", "Status", "Reported By", "Assigned To", "Date Reported", "Last Modified"};
        incidentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        incidentTable = new JTable(incidentTableModel);
        Theme.applyTableTheme(incidentTable);

        incidentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && incidentTable.getSelectedRow() != -1) {
                    openSelectedIncident(incidentTable, incidentTableModel);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(incidentTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar: View, Add, Edit, Assign Analyst, Resolve, Delete
        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomActions.setOpaque(false);

        JButton btnView = Theme.createButton("Investigate / Dossier", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnView.addActionListener(e -> openSelectedIncident(incidentTable, incidentTableModel));

        JButton btnAdd = Theme.createButton("+ Add Threat", Theme.ACCENT_PRIMARY, Color.WHITE);
        btnAdd.addActionListener(e -> openNewIncidentDialog());

        JButton btnEdit = Theme.createButton("Edit Incident", Theme.ACCENT_SLATE, Color.WHITE);
        btnEdit.addActionListener(e -> editSelectedIncident());

        JButton btnAssign = Theme.createButton("Assign Analyst", Theme.STATUS_INVESTIGATION, Color.WHITE);
        btnAssign.addActionListener(e -> assignSelectedIncident());

        JButton btnResolve = Theme.createButton("Quick Resolve", Theme.STATUS_RESOLVED, Color.WHITE);
        btnResolve.addActionListener(e -> resolveSelectedIncident());

        JButton btnDelete = Theme.createButton("Delete Incident", Theme.SEVERITY_CRITICAL, Color.WHITE);
        btnDelete.addActionListener(e -> deleteSelectedIncident());

        bottomActions.add(btnView);
        bottomActions.add(btnAdd);
        bottomActions.add(btnEdit);
        bottomActions.add(btnAssign);
        bottomActions.add(btnResolve);
        bottomActions.add(btnDelete);

        panel.add(bottomActions, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Card 3: Activity Audit Log Panel
     */
    private JPanel createActivityLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JLabel title = new JLabel("SOC SECURITY ACTIVITY AUDIT TRAIL");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_CYAN);

        JButton btnRefreshLogs = Theme.createButton("Refresh Logs", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnRefreshLogs.addActionListener(e -> refreshLogTable());

        head.add(title, BorderLayout.WEST);
        head.add(btnRefreshLogs, BorderLayout.EAST);
        panel.add(head, BorderLayout.NORTH);

        String[] cols = {"Log ID", "Timestamp", "Operator / User", "Action Performed", "Incident Ref #"};
        logTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        logTable = new JTable(logTableModel);
        Theme.applyTableTheme(logTable);

        JScrollPane scroll = new JScrollPane(logTable);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // --- Action Methods ---

    private void openNewIncidentDialog() {
        new IncidentForm(this, incidentService, currentUser, null, this::refreshAllData).setVisible(true);
    }

    private void openSelectedIncident(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) model.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);

        if (inc != null) {
            new IncidentFrame(inc, incidentService, currentUser, this::refreshAllData).setVisible(true);
        }
    }

    private void editSelectedIncident() {
        int row = incidentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) incidentTableModel.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);

        if (inc != null) {
            new IncidentForm(this, incidentService, currentUser, inc, this::refreshAllData).setVisible(true);
        }
    }

    private void assignSelectedIncident() {
        int row = incidentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident to assign.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) incidentTableModel.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);
        if (inc == null) return;

        List<User> users = incidentService.getAllUsers();
        java.util.List<String> userOptions = new java.util.ArrayList<>();
        userOptions.add("unassigned");
        for (User u : users) {
            userOptions.add(u.getUsername());
        }

        String currentAssignee = inc.getAssignedTo() != null ? inc.getAssignedTo() : "unassigned";
        JComboBox<String> combo = Theme.createComboBox(userOptions.toArray(new String[0]));
        combo.setSelectedItem(currentAssignee);

        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        p.add(new JLabel("Assign Incident #" + incidentId + " to Security Analyst:"));
        p.add(combo);

        int result = JOptionPane.showConfirmDialog(this, p, "Delegate / Reassign Threat", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String selected = (String) combo.getSelectedItem();
            boolean success = incidentService.assignIncident(incidentId, selected, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "Incident #" + incidentId + " successfully delegated to: " + selected, "Assignment Updated", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to reassign incident.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resolveSelectedIncident() {
        int row = incidentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident to resolve.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) incidentTableModel.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);

        String notes = JOptionPane.showInputDialog(this, "Enter mitigation containment notes for Incident #" + incidentId + ":", "Quick Resolve", JOptionPane.QUESTION_MESSAGE);
        if (notes != null && !notes.trim().isEmpty()) {
            boolean success = incidentService.updateIncidentStatus(incidentId, "Resolved", currentUser);
            if (success) {
                if (inc != null) {
                    inc.setResolutionNotes(notes.trim());
                    inc.setStatus("Resolved");
                    incidentService.updateIncident(inc, currentUser);
                }
                JOptionPane.showMessageDialog(this, "Incident #" + incidentId + " marked as Resolved.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            }
        }
    }

    private void deleteSelectedIncident() {
        int row = incidentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int incidentId = (int) incidentTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to permanently delete incident #" + incidentId + "?\nThis action will be recorded in the SOC audit trail.", 
                "Confirm Incident Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = incidentService.deleteIncident(incidentId, currentUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "Incident #" + incidentId + " successfully deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete incident.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void applyIncidentFilter() {
        String keyword = txtSearch.getText().trim();
        String category = (String) cbFilterCategory.getSelectedItem();
        String severity = (String) cbFilterSeverity.getSelectedItem();
        String status = (String) cbFilterStatus.getSelectedItem();

        List<Incident> results = incidentService.searchAndFilter(keyword, category, severity, status);
        populateIncidentTable(results);
    }

    public void refreshAllData() {
        // 1. KPI Cards
        Map<String, Integer> metrics = incidentService.getDashboardMetrics();
        lblTotalCount.setText(String.valueOf(metrics.getOrDefault("total", 0)));
        lblOpenCount.setText(String.valueOf(metrics.getOrDefault("open", 0)));
        lblCriticalCount.setText(String.valueOf(metrics.getOrDefault("critical", 0)));
        lblResolvedCount.setText(String.valueOf(metrics.getOrDefault("resolved", 0)));

        // 2. Distributions
        updateDistributionPanels(metrics.getOrDefault("total", 0));

        // 3. Recent Table
        recentTableModel.setRowCount(0);
        List<Incident> recent = incidentService.getRecentIncidents(8);
        for (Incident inc : recent) {
            recentTableModel.addRow(new Object[]{
                    inc.getIncidentId(),
                    inc.getTitle(),
                    inc.getCategory(),
                    inc.getSeverity(),
                    inc.getStatus(),
                    inc.getReportedBy(),
                    inc.getAssignedTo(),
                    inc.getReportedDate()
            });
        }

        // 4. Incident Management Table
        refreshIncidentTable();

        // 5. Logs Table
        refreshLogTable();

        // 6. Reports Panel
        if (reportsPanel != null) {
            reportsPanel.refreshReportData();
        }

        // 7. Users Panel
        if (userManagementPanel != null) {
            userManagementPanel.refreshUsers();
        }
    }

    private void updateDistributionPanels(int total) {
        if (sevDistPanel == null || statDistPanel == null) return;

        // Severity Distribution
        sevDistPanel.removeAll();
        JLabel lblSev = new JLabel("INCIDENT SEVERITY DISTRIBUTION");
        lblSev.setFont(Theme.FONT_HEADER);
        lblSev.setForeground(Theme.ACCENT_SKY);
        sevDistPanel.add(lblSev);
        sevDistPanel.add(Box.createVerticalStrut(6));

        Map<String, Integer> sevMap = incidentService.getSeverityDistribution();
        for (String sev : Theme.SEVERITIES) {
            int count = sevMap.getOrDefault(sev, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            sevDistPanel.add(createMiniBar(sev, count, pct, Theme.getSeverityColor(sev)));
        }
        sevDistPanel.revalidate();
        sevDistPanel.repaint();

        // Status Distribution
        statDistPanel.removeAll();
        JLabel lblStat = new JLabel("INCIDENT STATUS DISTRIBUTION");
        lblStat.setFont(Theme.FONT_HEADER);
        lblStat.setForeground(Theme.ACCENT_SKY);
        statDistPanel.add(lblStat);
        statDistPanel.add(Box.createVerticalStrut(6));

        Map<String, Integer> statMap = incidentService.getStatusDistribution();
        for (String st : Theme.STATUSES) {
            int count = statMap.getOrDefault(st, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            statDistPanel.add(createMiniBar(st, count, pct, Theme.getStatusColor(st)));
        }
        statDistPanel.revalidate();
        statDistPanel.repaint();
    }

    private JPanel createMiniBar(String label, int count, double percentage, Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(800, 20));

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(130, 18));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.round(percentage));
        bar.setForeground(color);
        bar.setBackground(Theme.BG_PANEL);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 8));

        JLabel val = new JLabel(count + " (" + (int) percentage + "%)");
        val.setFont(Theme.FONT_SMALL);
        val.setForeground(color);
        val.setPreferredSize(new Dimension(65, 18));
        val.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(lbl, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        row.add(val, BorderLayout.EAST);
        return row;
    }

    private void refreshIncidentTable() {
        populateIncidentTable(incidentService.getAllIncidents());
    }

    private void populateIncidentTable(List<Incident> incidents) {
        if (incidentTableModel == null) return;
        incidentTableModel.setRowCount(0);
        for (Incident inc : incidents) {
            incidentTableModel.addRow(new Object[]{
                    inc.getIncidentId(),
                    inc.getTitle(),
                    inc.getCategory(),
                    inc.getSeverity(),
                    inc.getStatus(),
                    inc.getReportedBy(),
                    inc.getAssignedTo(),
                    inc.getReportedDate(),
                    inc.getUpdatedDate()
            });
        }
    }

    private void refreshLogTable() {
        if (logTableModel == null) return;
        logTableModel.setRowCount(0);
        List<ActivityLog> logs = incidentService.getAllLogs();
        for (ActivityLog l : logs) {
            logTableModel.addRow(new Object[]{
                    l.getLogId(),
                    l.getTimestamp(),
                    l.getUsername() != null ? l.getUsername() : ("User #" + l.getUserId()),
                    l.getAction(),
                    l.getIncidentId() > 0 ? ("#" + l.getIncidentId()) : "—"
            });
        }
    }

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            lblClock.setText(sdf.format(new Date()) + " ");
        });
        timer.start();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to end your Administrator session and log out?", 
                "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            incidentService.logUserLogout(currentUser);
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
