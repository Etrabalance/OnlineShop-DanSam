import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

// Палитра и оформление перенесены из AppStyle второго присланного проекта.
public final class AppStyle {
    public static final Color BACKGROUND = new Color(173, 124, 255);
    public static final Color PRIMARY = new Color(97, 54, 202);
    public static final Color SIDEBAR = new Color(68, 39, 145);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(42, 38, 54);
    public static final Color BORDER = new Color(215, 207, 230);
    public static final Color SELECTED = new Color(226, 216, 247);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);

    private AppStyle() { }

    public static void configure() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        for (Object key : java.util.Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, new FontUIResource(BODY_FONT));
        }
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("ComboBox.selectionBackground", SELECTED);
        UIManager.put("ComboBox.selectionForeground", TEXT);
    }

    public static void styleHeader(JPanel panel, JLabel title) {
        panel.setBackground(PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);
    }

    public static void styleSidebar(JPanel panel) {
        panel.setBackground(SIDEBAR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
    }

    public static void styleCard(JPanel panel) {
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
    }

    public static void styleButton(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setFont(BUTTON_FONT);
        button.setBackground(CARD);
        button.setForeground(TEXT);
        button.setFocusPainted(true);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
    }

    public static void primary(JButton button) {
        styleButton(button);
        button.setBackground(PRIMARY);
        button.setForeground(CARD);
    }

    public static void navigation(JButton button, boolean selected) {
        styleButton(button);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(selected ? CARD : SIDEBAR);
        button.setForeground(selected ? SIDEBAR : CARD);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 38));
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setFont(BUTTON_FONT);
        header.setHorizontalAlignment(SwingConstants.LEFT);
        header.setBackground(PRIMARY);
        header.setForeground(CARD);
        header.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
        header.setOpaque(true);
        table.getTableHeader().setDefaultRenderer(header);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
        table.setDefaultRenderer(Object.class, cell);
    }

    public static JScrollPane scroll(JComponent component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        return scroll;
    }

    public static void styleForm(Container container) {
        container.setBackground(CARD);
        for (Component component : container.getComponents()) {
            component.setFont(BODY_FONT);
            component.setForeground(TEXT);
            if (component instanceof JTextField field) {
                field.setBackground(CARD);
                field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            } else if (component instanceof JButton button) styleButton(button);
            else if (component instanceof JComboBox<?> box) box.setBackground(CARD);
            else if (component instanceof JPanel panel) styleForm(panel);
        }
    }
}
