package com.cybershield.ui;

import com.cybershield.models.ActivityLog;
import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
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
 * Dedicated Security Analyst Dashboard Frame (Requirement 2.B).
 * Focuses strictly on assigned threat triage, incident investigations,
 * status transitions, resolution notes, and personal operator activity.
 */
public class AnalystDashboardFrame extends JFrame {

    private final User currentUser;
    private final IncidentService incidentService;

    // Card Layout
    private CardLayout cardLayout;
    private JPanel contentCards;

    // Personal KPI Stat labels
    private JLabel lblMyTotal;
    private JLabel lblMyOpen;
    private JLabel lblMyCritical;
    private JLabel lblMyResolved;

    // Personal Progress Breakdown panels
    private JPanel assignedSevPanel;
    private JPanel assignedStatPanel;

    // Tables
    private JTable recentAssignedTable;
    private DefaultTableModel recentAssignedModel;
    private JTable myIncidentsTable;
    private DefaultTableModel myIncidentsModel;
    private JTable allIncidentsTable;
    private DefaultTableModel allIncidentsModel;
    private JTable myActivityTable;
    private DefaultTableModel myActivityModel;

    // Search fields
    private JTextField txtMySearch;
    private JTextField txtAllSearch;
    private JComboBox<String> cbMySeverity;
    private JComboBox<String> cbMyStatus;

    // Clock
    private JLabel lblClock;

    public AnalystDashboardFrame(User currentUser) {
        super("CYBERSHIELD // SECURITY ANALYST WORKSPACE — " + currentUser.getUsername());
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

        contentCards.add(createAnalystOverviewPanel(), "ANALYST_OVERVIEW");
        contentCards.add(createMyAssignedIncidentsPanel(), "MY_INCIDENTS");
        contentCards.add(createAllIncidentsReadOnlyPanel(), "ALL_INCIDENTS");
        contentCards.add(createMyActivityPanel(), "MY_ACTIVITY");

        add(contentCards, BorderLayout.CENTER);
    }

    /**
     * Top Analyst Status & Identity Bar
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

        JLabel lblTag = new JLabel("       SECURITY ANALYST WORKSPACE // INCIDENT TRIAGE");
        lblTag.setFont(Theme.FONT_SMALL);
        lblTag.setForeground(Theme.ACCENT_TEAL_DARK);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 0));
        titleStack.setOpaque(false);
        titleStack.add(lblTitle);
        titleStack.add(lblTag);

        brandPanel.add(titleStack);
        header.add(brandPanel, BorderLayout.WEST);

        // Center: Role Indicator Badge
        JPanel centerBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 16));
        centerBadge.setOpaque(false);

        JLabel analystBadge = new JLabel(" ROLE: SECURITY ANALYST // ACTIVE INVESTIGATOR ");
        analystBadge.setFont(Theme.FONT_BODY_BOLD);
        analystBadge.setForeground(Theme.ACCENT_TEAL_DARK);
        analystBadge.setBackground(Theme.ACCENT_TEAL_LIGHT);
        analystBadge.setOpaque(true);
        analystBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_TEAL, 1, true),
                new EmptyBorder(4, 12, 4, 12)));
        centerBadge.add(analystBadge);

        header.add(centerBadge, BorderLayout.CENTER);

        // Right: Analyst info, Clock, Logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 14));
        userPanel.setOpaque(false);

        lblClock = new JLabel("00:00:00 UTC");
        lblClock.setFont(Theme.FONT_MONO);
        lblClock.setForeground(Theme.TEXT_MUTED);

        JLabel lblUser = new JLabel("Analyst: " + currentUser.getUsername());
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
     * Left Sidebar Navigation for Security Analysts (Requirement 2.B)
     */
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, Theme.BORDER_SUBTLE));

        sidebar.add(Box.createVerticalStrut(20));

        JLabel navTitle = new JLabel("  ANALYST CONSOLE");
        navTitle.setFont(Theme.FONT_SMALL);
        navTitle.setForeground(Theme.TEXT_DIM);
        sidebar.add(navTitle);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createNavButton("Analyst Dashboard", "ANALYST_OVERVIEW"));
        sidebar.add(createNavButton("My Assigned Incidents", "MY_INCIDENTS"));
        sidebar.add(createNavButton("All Incidents (Read-Only)", "ALL_INCIDENTS"));
        sidebar.add(createNavButton("+ Report New Incident", "REPORT_INCIDENT"));
        sidebar.add(createNavButton("Investigation Dossier", "OPEN_DOSSIER"));
        sidebar.add(createNavButton("My Activity History", "MY_ACTIVITY"));

        sidebar.add(Box.createVerticalGlue());

        // Quick Personal Status Box
        JPanel statusBox = new JPanel();
        statusBox.setLayout(new BoxLayout(statusBox, BoxLayout.Y_AXIS));
        statusBox.setOpaque(false);
        statusBox.setBorder(new EmptyBorder(12, 16, 16, 16));

        JLabel lblDuty = new JLabel("Status: On Active Duty");
        lblDuty.setFont(Theme.FONT_SMALL);
        lblDuty.setForeground(Theme.STATUS_RESOLVED);

        JLabel lblPerms = new JLabel("Permissions: Assigned Incidents");
        lblPerms.setFont(Theme.FONT_SMALL);
        lblPerms.setForeground(Theme.TEXT_MUTED);

        statusBox.add(lblDuty);
        statusBox.add(Box.createVerticalStrut(4));
        statusBox.add(lblPerms);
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
            if ("REPORT_INCIDENT".equals(targetCard)) {
                new IncidentForm(this, incidentService, currentUser, null, this::refreshAllData).setVisible(true);
            } else if ("OPEN_DOSSIER".equals(targetCard)) {
                openFirstAssignedDossier();
            } else {
                cardLayout.show(contentCards, targetCard);
                refreshAllData();
            }
        });

        return btn;
    }

    /**
     * Card 1: Analyst Personal Dashboard Overview
     */
    private JPanel createAnalystOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top 4 Personal Metric Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 110));

        lblMyTotal = new JLabel("0", SwingConstants.CENTER);
        lblMyOpen = new JLabel("0", SwingConstants.CENTER);
        lblMyCritical = new JLabel("0", SwingConstants.CENTER);
        lblMyResolved = new JLabel("0", SwingConstants.CENTER);

        statsPanel.add(createMetricCard("MY ASSIGNED THREATS", lblMyTotal, Theme.ACCENT_CYAN));
        statsPanel.add(createMetricCard("MY OPEN TASKS", lblMyOpen, Theme.STATUS_INVESTIGATION));
        statsPanel.add(createMetricCard("MY CRITICAL THREATS", lblMyCritical, Theme.SEVERITY_CRITICAL));
        statsPanel.add(createMetricCard("MY RESOLVED THREATS", lblMyResolved, Theme.STATUS_RESOLVED));

        panel.add(statsPanel, BorderLayout.NORTH);

        // Center: Investigation Progress & Recently Assigned Incidents
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        // Investigation Progress row
        JPanel progressRow = new JPanel(new GridLayout(1, 2, 16, 0));
        progressRow.setOpaque(false);
        progressRow.setPreferredSize(new Dimension(0, 150));

        assignedSevPanel = Theme.createCardPanel();
        assignedSevPanel.setLayout(new BoxLayout(assignedSevPanel, BoxLayout.Y_AXIS));

        assignedStatPanel = Theme.createCardPanel();
        assignedStatPanel.setLayout(new BoxLayout(assignedStatPanel, BoxLayout.Y_AXIS));

        progressRow.add(assignedSevPanel);
        progressRow.add(assignedStatPanel);
        center.add(progressRow, BorderLayout.NORTH);

        // Recently Assigned Incidents
        JPanel tableSection = new JPanel(new BorderLayout(0, 8));
        tableSection.setOpaque(false);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JLabel lblTitle = new JLabel("RECENTLY ASSIGNED INCIDENTS (Double-click to investigate)");
        lblTitle.setFont(Theme.FONT_HEADER);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel actBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actBtns.setOpaque(false);

        JButton btnReport = Theme.createButton("+ Report Incident", Theme.ACCENT_BLUE, Color.WHITE);
        btnReport.addActionListener(e -> new IncidentForm(this, incidentService, currentUser, null, this::refreshAllData).setVisible(true));

        JButton btnRefresh = Theme.createButton("Refresh", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> refreshAllData());

        actBtns.add(btnReport);
        actBtns.add(btnRefresh);

        head.add(lblTitle, BorderLayout.WEST);
        head.add(actBtns, BorderLayout.EAST);
        tableSection.add(head, BorderLayout.NORTH);

        String[] cols = {"ID", "Title", "Category", "Severity", "Status", "Reported By", "Date Reported"};
        recentAssignedModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentAssignedTable = new JTable(recentAssignedModel);
        Theme.applyTableTheme(recentAssignedTable);

        recentAssignedTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && recentAssignedTable.getSelectedRow() != -1) {
                    openIncidentDossier(recentAssignedTable, recentAssignedModel);
                }
            }
        });

        JScrollPane sp = new JScrollPane(recentAssignedTable);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        tableSection.add(sp, BorderLayout.CENTER);

        center.add(tableSection, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel val, Color accent) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(accent);
                g2.fillRect(0, 0, 5, getHeight());
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SMALL);
        t.setForeground(Theme.TEXT_MUTED);

        val.setFont(Theme.FONT_STAT_VAL);
        val.setForeground(accent);

        card.add(t, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);

        return card;
    }

    /**
     * Card 2: My Assigned Incidents View (Focus of the Analyst's work)
     */
    private JPanel createMyAssignedIncidentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Filter Bar
        JPanel filterBar = Theme.createCardPanel();
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));

        JLabel lblSearch = new JLabel("Filter My Incidents:");
        lblSearch.setFont(Theme.FONT_BODY_BOLD);
        lblSearch.setForeground(Theme.TEXT_PRIMARY);

        txtMySearch = Theme.createTextField();
        txtMySearch.setPreferredSize(new Dimension(170, 32));
        txtMySearch.addActionListener(e -> filterMyIncidents());

        JButton btnSearch = Theme.createButton("Filter", Theme.ACCENT_BLUE, Color.WHITE);
        btnSearch.addActionListener(e -> filterMyIncidents());

        cbMySeverity = Theme.createComboBox(new String[]{"All", "Critical", "High", "Medium", "Low"});
        cbMySeverity.setPreferredSize(new Dimension(120, 34));
        cbMySeverity.addActionListener(e -> filterMyIncidents());

        String[] statFilterItems = new String[Theme.STATUSES.length + 1];
        statFilterItems[0] = "All";
        System.arraycopy(Theme.STATUSES, 0, statFilterItems, 1, Theme.STATUSES.length);
        cbMyStatus = Theme.createComboBox(statFilterItems);
        cbMyStatus.setPreferredSize(new Dimension(150, 34));
        cbMyStatus.addActionListener(e -> filterMyIncidents());

        JButton btnReset = Theme.createButton("Clear", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnReset.addActionListener(e -> {
            txtMySearch.setText("");
            cbMySeverity.setSelectedIndex(0);
            cbMyStatus.setSelectedIndex(0);
            refreshMyIncidentsTable();
        });

        JLabel lblSev = new JLabel("Severity:");
        lblSev.setFont(Theme.FONT_BODY_BOLD);
        lblSev.setForeground(Theme.TEXT_PRIMARY);

        JLabel lblStat = new JLabel("Status:");
        lblStat.setFont(Theme.FONT_BODY_BOLD);
        lblStat.setForeground(Theme.TEXT_PRIMARY);

        filterBar.add(lblSearch);
        filterBar.add(txtMySearch);
        filterBar.add(btnSearch);
        filterBar.add(lblSev);
        filterBar.add(cbMySeverity);
        filterBar.add(lblStat);
        filterBar.add(cbMyStatus);
        filterBar.add(btnReset);

        panel.add(filterBar, BorderLayout.NORTH);

        // Center Table
        String[] cols = {"ID", "Title", "Category", "Severity", "Status", "Reported By", "Date Reported", "Last Modified"};
        myIncidentsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myIncidentsTable = new JTable(myIncidentsModel);
        Theme.applyTableTheme(myIncidentsTable);

        myIncidentsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && myIncidentsTable.getSelectedRow() != -1) {
                    openIncidentDossier(myIncidentsTable, myIncidentsModel);
                }
            }
        });

        JScrollPane sp = new JScrollPane(myIncidentsTable);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        panel.add(sp, BorderLayout.CENTER);

        // Action Toolbar
        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomActions.setOpaque(false);

        JButton btnInvestigate = Theme.createButton("Investigate Dossier", Theme.ACCENT_PRIMARY, Color.WHITE);
        btnInvestigate.addActionListener(e -> openIncidentDossier(myIncidentsTable, myIncidentsModel));

        JButton btnEdit = Theme.createButton("Edit Incident", Theme.ACCENT_SLATE, Color.WHITE);
        btnEdit.addActionListener(e -> editMyIncident());

        JButton btnQuickResolve = Theme.createButton("Resolve Threat", Theme.STATUS_RESOLVED, Color.WHITE);
        btnQuickResolve.addActionListener(e -> resolveMyIncident());

        bottomActions.add(btnInvestigate);
        bottomActions.add(btnEdit);
        bottomActions.add(btnQuickResolve);

        panel.add(bottomActions, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Card 3: All Incidents (Read-Only Mode for Analysts)
     */
    private JPanel createAllIncidentsReadOnlyPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Info Banner reminding analyst of read-only scope
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(240, 253, 250));
        banner.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_TEAL, 1),
                new EmptyBorder(8, 14, 8, 14)));

        JLabel lblNotice = new JLabel("READ-ONLY INCIDENT DIRECTORY: You can view all organizational incidents. You can only edit or resolve incidents assigned to you.");
        lblNotice.setFont(Theme.FONT_BODY_BOLD);
        lblNotice.setForeground(Theme.ACCENT_TEAL_DARK);
        banner.add(lblNotice, BorderLayout.CENTER);

        panel.add(banner, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Title", "Category", "Severity", "Status", "Reported By", "Assigned To", "Date Reported"};
        allIncidentsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        allIncidentsTable = new JTable(allIncidentsModel);
        Theme.applyTableTheme(allIncidentsTable);

        allIncidentsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && allIncidentsTable.getSelectedRow() != -1) {
                    openIncidentDossier(allIncidentsTable, allIncidentsModel);
                }
            }
        });

        JScrollPane sp = new JScrollPane(allIncidentsTable);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        panel.add(sp, BorderLayout.CENTER);

        // Bottom Actions
        JPanel actBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actBar.setOpaque(false);

        JButton btnView = Theme.createButton("View Dossier", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnView.addActionListener(e -> openIncidentDossier(allIncidentsTable, allIncidentsModel));

        JButton btnTryEdit = Theme.createButton("Edit (Assigned Only)", Theme.ACCENT_BLUE, Color.WHITE);
        btnTryEdit.addActionListener(e -> tryEditFromAllIncidents());

        actBar.add(btnView);
        actBar.add(btnTryEdit);

        panel.add(actBar, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Card 4: My Activity History
     */
    private JPanel createMyActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JLabel title = new JLabel("MY OPERATOR ACTIVITY HISTORY");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.STATUS_RESOLVED);

        JButton btnRefresh = Theme.createButton("Refresh History", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> refreshMyActivityTable());

        head.add(title, BorderLayout.WEST);
        head.add(btnRefresh, BorderLayout.EAST);
        panel.add(head, BorderLayout.NORTH);

        String[] cols = {"Log ID", "Timestamp", "Action Description", "Incident Ref #"};
        myActivityModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myActivityTable = new JTable(myActivityModel);
        Theme.applyTableTheme(myActivityTable);

        JScrollPane sp = new JScrollPane(myActivityTable);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    // --- Action Methods ---

    private void openFirstAssignedDossier() {
        List<Incident> myIncidents = incidentService.getIncidentsByAssignee(currentUser.getUsername());
        if (myIncidents.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You currently have no incidents assigned to you.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new IncidentFrame(myIncidents.get(0), incidentService, currentUser, this::refreshAllData).setVisible(true);
    }

    private void openIncidentDossier(JTable table, DefaultTableModel model) {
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

    private void editMyIncident() {
        int row = myIncidentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) myIncidentsModel.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);
        if (inc != null) {
            if (!incidentService.canEditIncident(currentUser, inc)) {
                JOptionPane.showMessageDialog(this, 
                        "Permission Denied: You cannot modify an incident assigned to another analyst.", 
                        "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new IncidentForm(this, incidentService, currentUser, inc, this::refreshAllData).setVisible(true);
        }
    }

    private void resolveMyIncident() {
        int row = myIncidentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident to resolve.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) myIncidentsModel.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);
        if (inc != null) {
            String notes = JOptionPane.showInputDialog(this, 
                    "Enter resolution & mitigation notes for Incident #" + incidentId + ":", 
                    "Resolve Assigned Threat", JOptionPane.QUESTION_MESSAGE);
            if (notes != null && !notes.trim().isEmpty()) {
                inc.setResolutionNotes(notes.trim());
                inc.setStatus("Resolved");
                boolean success = incidentService.updateIncident(inc, currentUser);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Incident #" + incidentId + " marked as Resolved.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to resolve incident.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void tryEditFromAllIncidents() {
        int row = allIncidentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an incident first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incidentId = (int) allIncidentsModel.getValueAt(row, 0);
        Incident inc = incidentService.getIncidentById(incidentId);
        if (inc != null) {
            // Check RBAC permission in service layer
            if (!incidentService.canEditIncident(currentUser, inc)) {
                JOptionPane.showMessageDialog(this, 
                        "Access Denied: Incident #" + incidentId + " is assigned to '" + inc.getAssignedTo() + "'.\n" +
                        "As a Security Analyst, you can only modify incidents assigned directly to you.", 
                        "Permission Restriction", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new IncidentForm(this, incidentService, currentUser, inc, this::refreshAllData).setVisible(true);
        }
    }

    private void filterMyIncidents() {
        String keyword = txtMySearch.getText().trim().toLowerCase();
        String sev = (String) cbMySeverity.getSelectedItem();
        String stat = (String) cbMyStatus.getSelectedItem();

        List<Incident> assigned = incidentService.getIncidentsByAssignee(currentUser.getUsername());
        myIncidentsModel.setRowCount(0);

        for (Incident inc : assigned) {
            boolean matchesKey = keyword.isEmpty() ||
                    String.valueOf(inc.getIncidentId()).contains(keyword) ||
                    inc.getTitle().toLowerCase().contains(keyword);
            boolean matchesSev = sev.equals("All") || inc.getSeverity().equalsIgnoreCase(sev);
            boolean matchesStat = stat.equals("All") || inc.getStatus().equalsIgnoreCase(stat);

            if (matchesKey && matchesSev && matchesStat) {
                myIncidentsModel.addRow(new Object[]{
                        inc.getIncidentId(),
                        inc.getTitle(),
                        inc.getCategory(),
                        inc.getSeverity(),
                        inc.getStatus(),
                        inc.getReportedBy(),
                        inc.getReportedDate(),
                        inc.getUpdatedDate()
                });
            }
        }
    }

    public void refreshAllData() {
        // 1. Personal KPIs
        Map<String, Integer> metrics = incidentService.getAssignedMetrics(currentUser.getUsername());
        int myTotal = metrics.getOrDefault("my_total", 0);
        lblMyTotal.setText(String.valueOf(myTotal));
        lblMyOpen.setText(String.valueOf(metrics.getOrDefault("my_open", 0)));
        lblMyCritical.setText(String.valueOf(metrics.getOrDefault("my_critical", 0)));
        lblMyResolved.setText(String.valueOf(metrics.getOrDefault("my_resolved", 0)));

        // 2. Personal Progress Mini-bars
        updateProgressPanels(myTotal);

        // 3. Recently Assigned Table
        recentAssignedModel.setRowCount(0);
        List<Incident> recent = incidentService.getRecentlyAssigned(currentUser.getUsername(), 8);
        for (Incident inc : recent) {
            recentAssignedModel.addRow(new Object[]{
                    inc.getIncidentId(),
                    inc.getTitle(),
                    inc.getCategory(),
                    inc.getSeverity(),
                    inc.getStatus(),
                    inc.getReportedBy(),
                    inc.getReportedDate()
            });
        }

        // 4. My Incidents Table
        refreshMyIncidentsTable();

        // 5. All Incidents Table
        refreshAllIncidentsTable();

        // 6. My Activity Table
        refreshMyActivityTable();
    }

    private void updateProgressPanels(int total) {
        if (assignedSevPanel == null || assignedStatPanel == null) return;

        // Assigned Severity Breakdown
        assignedSevPanel.removeAll();
        JLabel lblSev = new JLabel("MY THREATS BY SEVERITY");
        lblSev.setFont(Theme.FONT_HEADER);
        lblSev.setForeground(Theme.ACCENT_SKY);
        assignedSevPanel.add(lblSev);
        assignedSevPanel.add(Box.createVerticalStrut(6));

        Map<String, Integer> sevMap = incidentService.getAssignedSeverityDistribution(currentUser.getUsername());
        for (String sev : Theme.SEVERITIES) {
            int count = sevMap.getOrDefault(sev, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            assignedSevPanel.add(createMiniBar(sev, count, pct, Theme.getSeverityColor(sev)));
        }
        assignedSevPanel.revalidate();
        assignedSevPanel.repaint();

        // Assigned Status Breakdown
        assignedStatPanel.removeAll();
        JLabel lblStat = new JLabel("MY THREATS BY STATUS");
        lblStat.setFont(Theme.FONT_HEADER);
        lblStat.setForeground(Theme.ACCENT_SKY);
        assignedStatPanel.add(lblStat);
        assignedStatPanel.add(Box.createVerticalStrut(6));

        Map<String, Integer> statMap = incidentService.getAssignedStatusDistribution(currentUser.getUsername());
        for (String st : Theme.STATUSES) {
            int count = statMap.getOrDefault(st, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            assignedStatPanel.add(createMiniBar(st, count, pct, Theme.getStatusColor(st)));
        }
        assignedStatPanel.revalidate();
        assignedStatPanel.repaint();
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

    private void refreshMyIncidentsTable() {
        if (myIncidentsModel == null) return;
        myIncidentsModel.setRowCount(0);
        List<Incident> list = incidentService.getIncidentsByAssignee(currentUser.getUsername());
        for (Incident inc : list) {
            myIncidentsModel.addRow(new Object[]{
                    inc.getIncidentId(),
                    inc.getTitle(),
                    inc.getCategory(),
                    inc.getSeverity(),
                    inc.getStatus(),
                    inc.getReportedBy(),
                    inc.getReportedDate(),
                    inc.getUpdatedDate()
            });
        }
    }

    private void refreshAllIncidentsTable() {
        if (allIncidentsModel == null) return;
        allIncidentsModel.setRowCount(0);
        List<Incident> list = incidentService.getAllIncidents();
        for (Incident inc : list) {
            allIncidentsModel.addRow(new Object[]{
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
    }

    private void refreshMyActivityTable() {
        if (myActivityModel == null) return;
        myActivityModel.setRowCount(0);
        List<ActivityLog> logs = incidentService.getLogsForUser(currentUser.getUsername());
        for (ActivityLog l : logs) {
            myActivityModel.addRow(new Object[]{
                    l.getLogId(),
                    l.getTimestamp(),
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
                "Are you sure you want to end your Analyst session and log out?", 
                "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            incidentService.logUserLogout(currentUser);
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
