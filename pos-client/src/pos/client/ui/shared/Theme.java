package pos.client.ui.shared;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class Theme {
    public static final Color BG          = new Color(0x1A1A2E);
    public static final Color PANEL       = new Color(0x16213E);
    public static final Color CARD        = new Color(0x0F3460);
    public static final Color ACCENT      = new Color(0xE94560);
    public static final Color ACCENT2     = new Color(0x533483);
    public static final Color TEXT        = new Color(0xEEEEEE);
    public static final Color TEXT_MUTED  = new Color(0xAAAAAA);
    public static final Color SUCCESS     = new Color(0x2ECC71);
    public static final Color WARNING     = new Color(0xF39C12);
    public static final Color DANGER      = new Color(0xE74C3C);
    public static final Color INFO        = new Color(0x3498DB);

    public static final Font FONT_TITLE   = new Font("SansSerif", Font.BOLD,  22);
    public static final Font FONT_HEADER  = new Font("SansSerif", Font.BOLD,  15);
    public static final Font FONT_BODY    = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Monospaced", Font.PLAIN, 12);

    public static JButton primaryButton(String text) {
        return styledButton(text, ACCENT, Color.WHITE);
    }
    public static JButton secondaryButton(String text) {
        return styledButton(text, CARD, TEXT);
    }
    public static JButton successButton(String text) {
        return styledButton(text, SUCCESS, Color.WHITE);
    }
    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER, Color.WHITE);
    }
    public static JButton warningButton(String text) {
        // Шар/улбар шар дэвсгэр дээр харанхуй текст — уншихад илүү тохиромжтой
        return styledButton(text, WARNING, BG);
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(FONT_BODY);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    public static JTextField darkField() {
        JTextField f = new JTextField();
        f.setBackground(CARD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT2),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    public static JPasswordField darkPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setBackground(CARD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT2),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(FONT_BODY);
        return l;
    }

    public static JScrollPane darkScroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(PANEL);
        sp.getViewport().setBackground(PANEL);
        sp.setBorder(BorderFactory.createLineBorder(CARD));
        return sp;
    }

    public static void styleTable(JTable table) {
        table.setBackground(PANEL);
        table.setForeground(Color.WHITE);
        table.setFont(FONT_BODY);
        table.setGridColor(CARD);
        table.setRowHeight(30);
        table.setSelectionBackground(ACCENT2);
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);

        // Cell renderer — Windows L&F нь цагаан болгодог тул opaque тохируулна
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setOpaque(true);
                setBackground(sel ? ACCENT2 : (r % 2 == 0 ? PANEL : new Color(0x1C2B4A)));
                setForeground(Color.WHITE);
                setFont(FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(String.class, cellRenderer);

        // Header renderer — баганын гарчгийг тод цагаан өнгөөр гаргана
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setOpaque(true);
                setBackground(CARD);
                setForeground(Color.WHITE);
                setFont(FONT_HEADER);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 1, ACCENT),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                return this;
            }
        };
        table.getTableHeader().setBackground(CARD);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(FONT_HEADER);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(true);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
    }
}
