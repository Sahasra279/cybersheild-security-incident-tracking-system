package com.cybershield.ui;

import com.cybershield.models.Incident;
import com.cybershield.models.User;
import com.cybershield.services.IncidentService;
import com.cybershield.utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Reports and Analytics Module with CSV Export (Requirement 10).
 * Displays threat distributions by Severity, Category, and Status,
 * and allows exporting incident records to formatted CSV files.
 */
public class ReportsPanel extends JPanel {

    private final IncidentService incidentService;
    private final User currentUser;

    private JPanel statsCardsPanel;
    private JPanel severityBreakdownPanel;
    private JPanel statusBreakdownPanel;
    private JPanel categoryBreakdownPanel;

    public ReportsPanel(IncidentService incidentService, User currentUser) {
        this.incidentService = incidentService;
        this.currentUser = currentUser;

        initComponents();
        refreshReportData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header with CSV Export action
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("CYBERSHIELD SOC DEFENSE ANALYTICS & REPORTS");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_CYAN);

        JLabel subtitle = new JLabel("Aggregate threat intelligence, resolution efficiency, and export compliance audit records.");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        titleStack.add(title);
        titleStack.add(subtitle);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);

        JButton btnExportCSV = Theme.createButton("Export Incidents to CSV", Theme.ACCENT_BLUE, Color.WHITE);
        btnExportCSV.setToolTipText("Export all recorded incidents to a comma-separated values (.csv) file");
        btnExportCSV.addActionListener(e -> exportToCSV());

        JButton btnRefresh = Theme.createButton("Refresh", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> refreshReportData());

        headerActions.add(btnRefresh);
        headerActions.add(btnExportCSV);

        header.add(titleStack, BorderLayout.WEST);
        header.add(headerActions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Center scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Top Row: 4 Metric Cards
        statsCardsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsCardsPanel.setOpaque(false);
        statsCardsPanel.setMaximumSize(new Dimension(2000, 100));
        content.add(statsCardsPanel);
        content.add(Box.createVerticalStrut(18));

        // Middle Row: Severity & Status side-by-side
        JPanel middleRow = new JPanel(new GridLayout(1, 2, 16, 0));
        middleRow.setOpaque(false);
        middleRow.setMaximumSize(new Dimension(2000, 230));

        severityBreakdownPanel = Theme.createCardPanel();
        severityBreakdownPanel.setLayout(new BoxLayout(severityBreakdownPanel, BoxLayout.Y_AXIS));

        statusBreakdownPanel = Theme.createCardPanel();
        statusBreakdownPanel.setLayout(new BoxLayout(statusBreakdownPanel, BoxLayout.Y_AXIS));

        middleRow.add(severityBreakdownPanel);
        middleRow.add(statusBreakdownPanel);
        content.add(middleRow);
        content.add(Box.createVerticalStrut(18));

        // Bottom Row: Category breakdown
        categoryBreakdownPanel = Theme.createCardPanel();
        categoryBreakdownPanel.setLayout(new BoxLayout(categoryBreakdownPanel, BoxLayout.Y_AXIS));
        categoryBreakdownPanel.setMaximumSize(new Dimension(2000, 320));
        content.add(categoryBreakdownPanel);

        JScrollPane sp = new JScrollPane(content);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);

        add(sp, BorderLayout.CENTER);
    }

    public void refreshReportData() {
        Map<String, Integer> metrics = incidentService.getDashboardMetrics();
        int total = metrics.getOrDefault("total", 0);
        int open = metrics.getOrDefault("open", 0);
        int resolved = metrics.getOrDefault("resolved", 0);
        int critical = metrics.getOrDefault("critical", 0);
        double resolveRate = total > 0 ? ((double) resolved / total) * 100 : 0.0;

        // 1. Refresh Top Cards
        statsCardsPanel.removeAll();
        statsCardsPanel.add(createMiniCard("TOTAL RECORDED", String.valueOf(total), Theme.ACCENT_CYAN));
        statsCardsPanel.add(createMiniCard("ACTIVE / UNRESOLVED", String.valueOf(open), Theme.STATUS_INVESTIGATION));
        statsCardsPanel.add(createMiniCard("CRITICAL THREATS", String.valueOf(critical), Theme.SEVERITY_CRITICAL));
        statsCardsPanel.add(createMiniCard("RESOLUTION EFFICIENCY", String.format("%.1f%%", resolveRate), Theme.STATUS_RESOLVED));
        statsCardsPanel.revalidate();
        statsCardsPanel.repaint();

        // 2. Refresh Severity Breakdown (Requirement 3: Low=Green, Med=Yellow, High=Orange, Critical=Red)
        severityBreakdownPanel.removeAll();
        JLabel lblSevTitle = new JLabel("INCIDENTS BY SEVERITY LEVEL");
        lblSevTitle.setFont(Theme.FONT_HEADER);
        lblSevTitle.setForeground(Theme.ACCENT_SKY);
        severityBreakdownPanel.add(lblSevTitle);
        severityBreakdownPanel.add(Box.createVerticalStrut(10));

        Map<String, Integer> sevMap = incidentService.getSeverityDistribution();
        for (String sev : Theme.SEVERITIES) {
            int count = sevMap.getOrDefault(sev, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            severityBreakdownPanel.add(createBarRow(sev, count, pct, Theme.getSeverityColor(sev)));
            severityBreakdownPanel.add(Box.createVerticalStrut(6));
        }
        severityBreakdownPanel.revalidate();
        severityBreakdownPanel.repaint();

        // 3. Refresh Status Breakdown
        statusBreakdownPanel.removeAll();
        JLabel lblStatTitle = new JLabel("INCIDENTS BY STATUS");
        lblStatTitle.setFont(Theme.FONT_HEADER);
        lblStatTitle.setForeground(Theme.ACCENT_SKY);
        statusBreakdownPanel.add(lblStatTitle);
        statusBreakdownPanel.add(Box.createVerticalStrut(10));

        Map<String, Integer> statMap = incidentService.getStatusDistribution();
        for (String st : Theme.STATUSES) {
            int count = statMap.getOrDefault(st, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            statusBreakdownPanel.add(createBarRow(st, count, pct, Theme.getStatusColor(st)));
            statusBreakdownPanel.add(Box.createVerticalStrut(6));
        }
        statusBreakdownPanel.revalidate();
        statusBreakdownPanel.repaint();

        // 4. Refresh Category Breakdown
        categoryBreakdownPanel.removeAll();
        JLabel lblCatTitle = new JLabel("INCIDENTS BY THREAT CLASSIFICATION");
        lblCatTitle.setFont(Theme.FONT_HEADER);
        lblCatTitle.setForeground(Theme.ACCENT_SKY);
        categoryBreakdownPanel.add(lblCatTitle);
        categoryBreakdownPanel.add(Box.createVerticalStrut(10));

        Map<String, Integer> catMap = incidentService.getCategoryDistribution();
        for (String cat : Theme.CATEGORIES) {
            int count = catMap.getOrDefault(cat, 0);
            double pct = total > 0 ? ((double) count / total) * 100 : 0.0;
            categoryBreakdownPanel.add(createBarRow(cat, count, pct, Theme.ACCENT_CYAN));
            categoryBreakdownPanel.add(Box.createVerticalStrut(4));
        }
        categoryBreakdownPanel.revalidate();
        categoryBreakdownPanel.repaint();
    }

    private JPanel createMiniCard(String title, String val, Color color) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Theme.BORDER_CARD);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(color);
                g2.fillRect(0, 0, 4, getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SMALL);
        t.setForeground(Theme.TEXT_MUTED);

        JLabel v = new JLabel(val);
        v.setFont(Theme.FONT_STAT_VAL);
        v.setForeground(color);

        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private JPanel createBarRow(String label, int count, double percentage, Color barColor) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(2000, 24));

        JLabel lblName = new JLabel(label);
        lblName.setPreferredSize(new Dimension(160, 20));
        lblName.setFont(Theme.FONT_BODY);
        lblName.setForeground(Theme.TEXT_PRIMARY);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.round(percentage));
        bar.setForeground(barColor);
        bar.setBackground(new Color(229, 231, 235));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(180, 10));

        JLabel lblVal = new JLabel(String.format("%d (%.1f%%)", count, percentage));
        lblVal.setPreferredSize(new Dimension(85, 20));
        lblVal.setHorizontalAlignment(SwingConstants.RIGHT);
        lblVal.setFont(Theme.FONT_BODY_BOLD);
        lblVal.setForeground(barColor);

        row.add(lblName, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        row.add(lblVal, BorderLayout.EAST);
        return row;
    }

    private void exportToCSV() {
        List<Incident> incidents = incidentService.getAllIncidents();
        if (incidents.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no incidents recorded to export.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Incident Reports to CSV");
        chooser.setSelectedFile(new File("cybershield_incidents_report.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Comma Separated Files (*.csv)", "csv"));

        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            if (!selectedFile.getName().toLowerCase().endsWith(".csv")) {
                selectedFile = new File(selectedFile.getParentFile(), selectedFile.getName() + ".csv");
            }

            boolean success = incidentService.exportIncidentsToCSV(selectedFile, incidents);
            if (success) {
                JOptionPane.showMessageDialog(this, 
                        "Successfully exported " + incidents.size() + " incidents to:\n" + selectedFile.getAbsolutePath(), 
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export CSV file.", "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

