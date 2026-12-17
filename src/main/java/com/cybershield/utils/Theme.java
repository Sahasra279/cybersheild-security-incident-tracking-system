package com.cybershield.utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * SOC Theme Utility defining colors, fonts, styled components, and UI helpers
 * for the CyberShield Security Incident Tracking System.
 * Clean, professional WHITE/LIGHT design with dark charcoal text and tasteful teal accents.
 */
public class Theme {

    // --- Standard Categories ---
    public static final String[] CATEGORIES = {
        "Phishing Attack",
        "Malware Infection",
        "Ransomware",
        "Unauthorized Access",
        "Data Breach",
        "Network Intrusion",
        "Denial of Service",
        "Suspicious Activity",
        "Social Engineering",
        "Other"
    };

    // --- Standard Severity Levels ---
    public static final String[] SEVERITIES = {"Low", "Medium", "High", "Critical"};

    // --- Standard Statuses ---
    public static final String[] STATUSES = {
        "Reported",
        "Under Investigation",
        "In Progress",
        "Resolved",
        "Closed"
    };

    // --- Standard Roles ---
    public static final String[] ROLES = {"Administrator", "Security Analyst"};

    // =========================================================================
    // COLOR PALETTE: Professional Clean White / Light Theme
    // =========================================================================

    // --- Primary Backgrounds ---
    public static final Color BG_DARK = new Color(255, 255, 255);        // #FFFFFF Main window background
    public static final Color BG_PANEL = new Color(245, 246, 247);       // #F5F6F7 Dashboard & content panels
    public static final Color BG_CARD = new Color(255, 255, 255);        // #FFFFFF Card / Input background
    public static final Color BG_CARD_HOVER = new Color(241, 245, 249);  // #F1F5F9 Card & row hover
    public static final Color BG_SIDEBAR = new Color(248, 249, 250);     // #F8F9FA Clean light grey sidebar
    public static final Color BG_HEADER = new Color(255, 255, 255);      // #FFFFFF Top header bar

    // --- Tasteful Teal & Neutral Accents (Replacing harsh dark blues) ---
    public static final Color ACCENT_TEAL = new Color(13, 148, 136);     // #0D9488 Tasteful Teal
    public static final Color ACCENT_PRIMARY = ACCENT_TEAL;               // #0D9488 Primary Teal
    public static final Color ACCENT_TEAL_DARK = new Color(15, 118, 110);// #0F766E Deep Teal (for text & dark states)
    public static final Color ACCENT_TEAL_LIGHT = new Color(204, 251, 241); // #CCFBF1 Light Teal highlight/selection
    public static final Color ACCENT_BLUE = ACCENT_TEAL;                // #0D9488 Primary Action Teal
    public static final Color ACCENT_CYAN = ACCENT_TEAL_DARK;           // #0F766E High-contrast Dark Teal
    public static final Color ACCENT_SKY = ACCENT_TEAL;                 // #0D9488 Teal Accent
    public static final Color ACCENT_SLATE = new Color(51, 65, 85);     // #334155 Slate Neutral
    public static final Color ACCENT_NEUTRAL_BTN = new Color(241, 245, 249); // #F1F5F9 Neutral button background

    // --- Text Hierarchy: Crisp Dark Charcoal on Light Backgrounds ---
    public static final Color TEXT_PRIMARY = new Color(34, 34, 34);      // #222222 Dark charcoal / black
    public static final Color TEXT_MUTED = new Color(102, 102, 102);    // #666666 Medium grey
    public static final Color TEXT_DIM = new Color(140, 140, 140);      // #8C8C8C Dim grey for captions
    public static final Color TEXT_LIGHT = new Color(255, 255, 255);    // #FFFFFF Pure white (for colored buttons)

    // --- Borders & Separators ---
    public static final Color BORDER_SUBTLE = new Color(221, 221, 221);  // #DDDDDD Light grey border
    public static final Color BORDER_CARD = new Color(226, 232, 240);   // #E2E8F0 Subtle card outline
    public static final Color BORDER_ACTIVE = ACCENT_TEAL;              // #0D9488 Active / Focused Teal border

    // --- Severity Colors (Requirement 4: Low=Green, Med=Yellow/Amber, High=Orange, Critical=Red) ---
    public static final Color SEVERITY_LOW = new Color(22, 163, 74);      // #16A34A Green
    public static final Color SEVERITY_MEDIUM = new Color(217, 119, 6);   // #D97706 Amber / Yellow
    public static final Color SEVERITY_HIGH = new Color(234, 88, 12);     // #EA580C Orange
    public static final Color SEVERITY_CRITICAL = new Color(220, 38, 38); // #DC2626 Red

    // Severity Background Tint for Badges & Cards
    public static final Color SEVERITY_LOW_BG = new Color(220, 252, 231);     // #DCFCE7
    public static final Color SEVERITY_MEDIUM_BG = new Color(254, 243, 199);  // #FEF3C7
    public static final Color SEVERITY_HIGH_BG = new Color(255, 237, 213);    // #FFEDD5
    public static final Color SEVERITY_CRITICAL_BG = new Color(254, 226, 226);// #FEE2E2

    // --- Status Colors (Requirement 4) ---
    public static final Color STATUS_REPORTED = new Color(2, 132, 199);       // #0284C7 Sky/Slate Blue
    public static final Color STATUS_INVESTIGATION = new Color(124, 58, 237); // #7C3AED Purple
    public static final Color STATUS_IN_PROGRESS = new Color(13, 148, 136);   // #0D9488 Teal
    public static final Color STATUS_RESOLVED = new Color(22, 163, 74);       // #16A34A Emerald Green
    public static final Color STATUS_CLOSED = new Color(100, 116, 139);       // #64748B Muted Slate

    // --- Fonts ---
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_STAT_VAL = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    static {
        applyGlobalLightUI();
    }

    /**
     * Initializes global Swing Look and Feel defaults for a cohesive light UI.
     */
    public static void applyGlobalLightUI() {
        try {
            UIManager.put("Panel.background", BG_PANEL);
            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.selectionBackground", ACCENT_TEAL_LIGHT);
            UIManager.put("ComboBox.selectionForeground", ACCENT_TEAL_DARK);
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.foreground", TEXT_PRIMARY);
            UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
            UIManager.put("PasswordField.background", Color.WHITE);
            UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
            UIManager.put("PasswordField.caretForeground", TEXT_PRIMARY);
            UIManager.put("TextArea.background", Color.WHITE);
            UIManager.put("TextArea.foreground", TEXT_PRIMARY);
            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.foreground", TEXT_PRIMARY);
            UIManager.put("Table.gridColor", new Color(241, 245, 249));
            UIManager.put("TableHeader.background", new Color(248, 250, 252));
            UIManager.put("TableHeader.foreground", new Color(51, 65, 85));
            UIManager.put("Label.foreground", TEXT_PRIMARY);
            UIManager.put("List.background", Color.WHITE);
            UIManager.put("List.foreground", TEXT_PRIMARY);
            UIManager.put("List.selectionBackground", ACCENT_TEAL_LIGHT);
            UIManager.put("List.selectionForeground", ACCENT_TEAL_DARK);
            UIManager.put("ScrollPane.background", Color.WHITE);
            UIManager.put("Viewport.background", Color.WHITE);
            UIManager.put("TabbedPane.background", Color.WHITE);
            UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
            UIManager.put("TabbedPane.selected", Color.WHITE);
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        } catch (Exception ignored) {
        }
    }

    /**
     * Creates a styled card container panel with rounded edges and subtle grey border.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(BORDER_CARD);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        return panel;
    }

    /**
     * Creates a styled button with hover states, rounded corners, and crisp contrast.
     */
    public static JButton createButton(String text, Color baseColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(textColor);
        button.setBackground(baseColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 16, 8, 16));

        boolean isLightBtn = baseColor.equals(Color.WHITE) || 
                             baseColor.equals(BG_PANEL) || 
                             baseColor.equals(BG_CARD) || 
                             baseColor.equals(ACCENT_NEUTRAL_BTN);

        button.addMouseListener(new MouseAdapter() {
            final Color normal = baseColor;
            final Color hover = isLightBtn ? new Color(230, 235, 240) : 
                                (baseColor.equals(ACCENT_TEAL) ? ACCENT_TEAL_DARK : baseColor.darker());

            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(normal);
                    button.repaint();
                }
            }
        });

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = c.isEnabled() ? c.getBackground() : new Color(241, 245, 249);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), 8, 8));

                // Add subtle border to light/neutral buttons
                if (isLightBtn) {
                    g2.setColor(BORDER_SUBTLE);
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0, 0, c.getWidth() - 1, c.getHeight() - 1, 8, 8));
                }
                g2.dispose();
                super.paint(g, c);
            }
        });

        return button;
    }

    /**
     * Creates a styled text field for light theme inputs.
     */
    public static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setSelectedTextColor(Color.WHITE);
        field.setSelectionColor(ACCENT_TEAL);
        field.setFont(FONT_BODY);
        field.setBorder(createInputBorder());
        return field;
    }

    /**
     * Creates a styled password field for light theme inputs.
     */
    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setSelectedTextColor(Color.WHITE);
        field.setSelectionColor(ACCENT_TEAL);
        field.setFont(FONT_BODY);
        field.setBorder(createInputBorder());
        return field;
    }

    /**
     * Creates a styled combo box with guaranteed white background, dark charcoal text,
     * crisp list popup rendering, and clean light-teal selection highlights.
     * Fixes invisible/white-on-white text issues completely.
     */
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> comboBox = new JComboBox<>(items);
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setFont(FONT_BODY);
        comboBox.setOpaque(true);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        // Custom list cell renderer: Pure white background, bold #222222 text, light teal selection
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(FONT_BODY);
                lbl.setOpaque(true);
                if (isSelected) {
                    lbl.setBackground(ACCENT_TEAL_LIGHT); // #CCFBF1 Light Teal
                    lbl.setForeground(ACCENT_TEAL_DARK);  // #0F766E Deep Teal
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);     // #222222 Dark charcoal
                }
                lbl.setBorder(new EmptyBorder(6, 12, 6, 12));
                return lbl;
            }
        });

        // Custom ComboBoxUI ensuring white background and neat arrow button across all OS LookAndFeels
        comboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                BasicArrowButton btn = new BasicArrowButton(
                        BasicArrowButton.SOUTH,
                        Color.WHITE,
                        new Color(230, 235, 240),
                        TEXT_MUTED,
                        Color.WHITE
                );
                btn.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                return btn;
            }
        });

        return comboBox;
    }

    /**
     * Standard padded input border with light grey border line.
     */
    public static Border createInputBorder() {
        return new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        );
    }

    /**
     * Color helper for severity text / indicators (Low=Green, Med=Yellow/Amber, High=Orange, Critical=Red).
     */
    public static Color getSeverityColor(String severity) {
        if (severity == null) return TEXT_MUTED;
        switch (severity.trim().toUpperCase()) {
            case "CRITICAL": return SEVERITY_CRITICAL;
            case "HIGH": return SEVERITY_HIGH;
            case "MEDIUM": return SEVERITY_MEDIUM;
            case "LOW": return SEVERITY_LOW;
            default: return TEXT_MUTED;
        }
    }

    /**
     * Color helper for status text / indicators.
     */
    public static Color getStatusColor(String status) {
        if (status == null) return TEXT_MUTED;
        switch (status.trim().toUpperCase()) {
            case "REPORTED":
            case "OPEN":
                return STATUS_REPORTED;
            case "UNDER INVESTIGATION":
                return STATUS_INVESTIGATION;
            case "IN PROGRESS":
                return STATUS_IN_PROGRESS;
            case "RESOLVED":
                return STATUS_RESOLVED;
            case "CLOSED":
                return STATUS_CLOSED;
            default:
                return TEXT_MUTED;
        }
    }

    /**
     * Creates a custom renderer for JTable cells matching the clean Light theme.
     * Alternates subtle white and off-white rows, highlights Severity and Status
     * with high-contrast colored indicators, and provides clean light-teal row selection.
     */
    public static void applyTableTheme(JTable table) {
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(241, 245, 249));
        table.setRowHeight(38);
        table.setFont(FONT_BODY);
        table.setSelectionBackground(ACCENT_TEAL_LIGHT);
        table.setSelectionForeground(ACCENT_TEAL_DARK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        // Header theme: clean light grey with subtle bottom separator
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(new Color(51, 65, 85));
        table.getTableHeader().setFont(FONT_HEADER);
        table.getTableHeader().setPreferredSize(new Dimension(100, 40));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_SUBTLE));

        // Default cell alignment, padding, and badge coloring
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, 
                                                          boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                c.setBorder(new EmptyBorder(0, 12, 0, 12));

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                }

                String text = (value != null) ? value.toString() : "";
                String colName = tbl.getColumnName(col);

                if ("Severity".equalsIgnoreCase(colName)) {
                    c.setForeground(getSeverityColor(text));
                    c.setFont(FONT_BODY_BOLD);
                } else if ("Status".equalsIgnoreCase(colName)) {
                    c.setForeground(getStatusColor(text));
                    c.setFont(FONT_BODY_BOLD);
                } else {
                    c.setForeground(isSelected ? ACCENT_TEAL_DARK : TEXT_PRIMARY);
                    c.setFont(FONT_BODY);
                }
                return c;
            }
        });
    }

    /**
     * Draws a clean modern CyberShield Vector Icon in tasteful teal gradient.
     */
    public static void drawShieldIcon(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int w = size;
        int h = size;
        Polygon shield = new Polygon();
        shield.addPoint(x + w / 2, y);
        shield.addPoint(x + w, y + h / 4);
        shield.addPoint(x + w, y + 2 * h / 3);
        shield.addPoint(x + w / 2, y + h);
        shield.addPoint(x, y + 2 * h / 3);
        shield.addPoint(x, y + h / 4);

        GradientPaint gp = new GradientPaint(x, y, ACCENT_TEAL, x + w, y + h, ACCENT_TEAL_DARK);
        g2.setPaint(gp);
        g2.fill(shield);

        g2.setColor(ACCENT_TEAL_DARK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(shield);

        g2.setColor(Color.WHITE);
        int dotSize = size / 5;
        g2.fillOval(x + w / 2 - dotSize / 2, y + h / 2 - dotSize / 2, dotSize, dotSize);

        g2.setStroke(new BasicStroke(1.8f));
        g2.drawLine(x + w / 2, y + h / 4, x + w / 2, y + h / 2 - dotSize / 2);
        g2.drawLine(x + w / 2, y + h / 2 + dotSize / 2, x + w / 2, y + 3 * h / 4);
    }
}
