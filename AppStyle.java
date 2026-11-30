package org.example;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Единый дизайн приложения: цвета, шрифты и методы оформления компонентов. */
public class AppStyle {

    // ---------- Цвета ----------
    public static final Color BACKGROUND   = new Color(0xF5F7FA); // фон окна
    public static final Color SURFACE      = Color.WHITE;         // фон карточек
    public static final Color SIDEBAR      = new Color(0x1E293B); // боковое меню
    public static final Color SIDEBAR_TEXT = new Color(0xCBD5E1);
    public static final Color BORDER       = new Color(0xE2E8F0);
    public static final Color TEXT         = new Color(0x0F172A);
    public static final Color MUTED        = new Color(0x64748B);
    public static final Color PRIMARY      = new Color(0x2563EB); // основной цвет
    public static final Color SUCCESS      = new Color(0x16A34A);
    public static final Color WARNING      = new Color(0xD97706);
    public static final Color DANGER       = new Color(0xDC2626);

    // ---------- Шрифты и размеры ----------
    public static final Font FONT       = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD  = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final int GAP = 12;

    public static Font font(int style, float size) {
        return FONT.deriveFont(style, size);
    }

    // ---------- Метки ----------
    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    // ---------- Кнопки и карточки ----------
    public static JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(8, 16, 8, 16));
        return button;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14));
    }

    public static void styleCard(JPanel panel) {
        panel.setBackground(SURFACE);
        panel.setBorder(cardBorder());
    }

    // ---------- Таблица ----------
    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(FONT);
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0xDBEAFE));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Заголовок таблицы
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setBackground(SIDEBAR);
                setForeground(Color.WHITE);
                setFont(FONT_BOLD);
                setHorizontalAlignment(SwingConstants.CENTER);
                return this;
            }
        };
        header.setDefaultRenderer(headerRenderer);
    }

    // ---------- Поля и списки ----------
    public static void styleTextField(JTextField field) {
        field.setFont(FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(FONT);
        box.setForeground(TEXT);
        box.setBackground(SURFACE);
    }

    public static void styleCheckBox(JCheckBox box) {
        box.setFont(FONT);
        box.setForeground(TEXT);
        box.setBackground(SURFACE);
        box.setFocusPainted(false);
    }

    public static void styleRadioButton(JRadioButton radio) {
        radio.setFont(FONT);
        radio.setForeground(TEXT);
        radio.setBackground(SURFACE);
        radio.setFocusPainted(false);
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(FONT);
        JTextField field = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        field.setFont(FONT);
        field.setForeground(TEXT);
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT);
        area.setForeground(TEXT);
        area.setBackground(SURFACE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    public static void styleProgressBar(JProgressBar bar) {
        bar.setFont(FONT_BOLD);
        bar.setForeground(PRIMARY);
        bar.setBackground(BORDER);
        bar.setStringPainted(true);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(300, 26));
    }

    // ---------- Вкладки и прокрутка ----------
    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_BOLD);
        tabs.setBackground(SURFACE);
        tabs.setForeground(TEXT);
    }

    public static void styleScrollPane(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
    }
}
