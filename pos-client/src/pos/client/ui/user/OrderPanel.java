package pos.client.ui.user;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class OrderPanel extends JPanel {

    private final int       userId;
    private final UserFrame parent;

    // сагс: itemId -> [нэр, үнэ, тоо]
    private final Map<Integer, Object[]> cart = new LinkedHashMap<>();

    private JPanel    menuGrid;
    private JPanel    cartPanel;
    private JLabel    cartTotalLabel;
    private JTextArea noteArea;
    private JComboBox<String> categoryFilter;
    private List<Object[]>    allItems = new ArrayList<>(); // id,name,desc,price,avail,catId,catName

    public OrderPanel(int userId, UserFrame parent) {
        super(new BorderLayout(10, 10));
        this.userId = userId;
        this.parent = parent;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        buildUI();
        loadMenu();
    }

    private void buildUI() {
        // Зүүн тал: цэс
        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setBackground(Theme.BG);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setBackground(Theme.BG);
        filterRow.add(Theme.label("Ангилал:"));
        categoryFilter = new JComboBox<>();
        categoryFilter.setBackground(Theme.CARD);
        categoryFilter.setForeground(Theme.TEXT);
        categoryFilter.setFont(Theme.FONT_BODY);
        categoryFilter.addItem("Бүгд");
        categoryFilter.addActionListener(e -> applyFilter());
        filterRow.add(categoryFilter);

        JButton refreshBtn = Theme.secondaryButton("↻ Шинэчлэх");
        refreshBtn.addActionListener(e -> loadMenu());
        filterRow.add(refreshBtn);
        leftPanel.add(filterRow, BorderLayout.NORTH);

        menuGrid = new JPanel(new GridLayout(0, 3, 10, 10));
        menuGrid.setBackground(Theme.BG);
        JScrollPane menuScroll = Theme.darkScroll(menuGrid);
        menuScroll.setPreferredSize(new Dimension(560, 0));
        leftPanel.add(menuScroll, BorderLayout.CENTER);

        // Баруун тал: сагс
        cartPanel = new JPanel();
        cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
        cartPanel.setBackground(Theme.PANEL);
        cartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel cartTitle = new JLabel("🛒 Сагс");
        cartTitle.setFont(Theme.FONT_HEADER);
        cartTitle.setForeground(Theme.ACCENT);
        cartPanel.add(cartTitle);
        cartPanel.add(Box.createVerticalStrut(8));

        JScrollPane cartScroll = Theme.darkScroll(cartPanel);
        cartScroll.setPreferredSize(new Dimension(280, 0));

        JPanel notePanel = new JPanel(new BorderLayout(0, 4));
        notePanel.setBackground(Theme.PANEL);
        notePanel.add(Theme.label("Тэмдэглэл / Онцгой хүсэлт:"), BorderLayout.NORTH);
        noteArea = new JTextArea(3, 20);
        noteArea.setBackground(Theme.CARD);
        noteArea.setForeground(Theme.TEXT);
        noteArea.setCaretColor(Theme.TEXT);
        noteArea.setFont(Theme.FONT_BODY);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        notePanel.add(new JScrollPane(noteArea), BorderLayout.CENTER);

        cartTotalLabel = new JLabel("Нийт: $0.00");
        cartTotalLabel.setFont(Theme.FONT_HEADER);
        cartTotalLabel.setForeground(Theme.SUCCESS);

        JButton clearBtn  = Theme.secondaryButton("Сагс цэвэрлэх");
        clearBtn.addActionListener(e -> { cart.clear(); rebuildCartUI(); });

        JButton orderBtn = Theme.primaryButton("ЗАХИАЛГА ӨГӨХ");
        orderBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        orderBtn.addActionListener(e -> placeOrder());

        JPanel rightOuter = new JPanel(new BorderLayout(0, 8));
        rightOuter.setBackground(Theme.PANEL);
        rightOuter.setBorder(BorderFactory.createLineBorder(Theme.CARD));
        rightOuter.add(cartScroll, BorderLayout.CENTER);

        JPanel bottomRight = new JPanel(new GridLayout(0, 1, 0, 6));
        bottomRight.setBackground(Theme.PANEL);
        bottomRight.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        bottomRight.add(notePanel);
        bottomRight.add(cartTotalLabel);
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 6, 0));
        btnRow.setBackground(Theme.PANEL);
        btnRow.add(clearBtn);
        btnRow.add(orderBtn);
        bottomRight.add(btnRow);
        rightOuter.add(bottomRight, BorderLayout.SOUTH);

        add(leftPanel,  BorderLayout.CENTER);
        add(rightOuter, BorderLayout.EAST);
    }

    private void loadMenu() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send("GET_MENU");
            }
            protected void done() {
                try {
                    String resp = get();
                    if (!resp.startsWith("OK")) return;
                    allItems.clear();
                    categoryFilter.removeAllItems();
                    categoryFilter.addItem("Бүгд");
                    Set<String> cats = new LinkedHashSet<>();
                    String[] tokens = resp.split("\\|");
                    for (int i = 1; i < tokens.length; i++) {
                        String[] f = tokens[i].split("~", -1);
                        Object[] row = {
                            Integer.parseInt(f[0]), f[1], f[2],
                            Double.parseDouble(f[3]), Integer.parseInt(f[4]),
                            Integer.parseInt(f[5]), f[6]
                        };
                        allItems.add(row);
                        cats.add(f[6]);
                    }
                    cats.forEach(categoryFilter::addItem);
                    applyFilter();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void applyFilter() {
        String sel = (String) categoryFilter.getSelectedItem();
        menuGrid.removeAll();
        for (Object[] item : allItems) {
            if ("Бүгд".equals(sel) || item[6].equals(sel)) {
                menuGrid.add(buildItemCard(item));
            }
        }
        menuGrid.revalidate();
        menuGrid.repaint();
    }

    private JPanel buildItemCard(Object[] item) {
        int    id    = (int)    item[0];
        String name  = (String) item[1];
        String desc  = (String) item[2];
        double price = (double) item[3];
        int    avail = (int)    item[4];

        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(avail == 1 ? Theme.ACCENT2 : Theme.DANGER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel nameLabel = new JLabel("<html><b>" + name + "</b></html>");
        nameLabel.setForeground(Theme.TEXT);
        nameLabel.setFont(Theme.FONT_BODY);

        JLabel descLabel = new JLabel("<html><small>" + (desc.isEmpty() ? " " : desc) + "</small></html>");
        descLabel.setForeground(Theme.TEXT_MUTED);
        descLabel.setFont(Theme.FONT_SMALL);

        JLabel priceLabel = new JLabel("$" + String.format("%.2f", price));
        priceLabel.setForeground(Theme.SUCCESS);
        priceLabel.setFont(Theme.FONT_HEADER);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.CARD);
        top.add(nameLabel, BorderLayout.NORTH);
        top.add(descLabel, BorderLayout.CENTER);

        JButton addBtn = avail == 1 ? Theme.primaryButton("+ Нэмэх") : Theme.dangerButton("Байхгүй");
        addBtn.setEnabled(avail == 1);
        addBtn.addActionListener(e -> addToCart(id, name, price));

        card.add(top,       BorderLayout.CENTER);
        card.add(priceLabel, BorderLayout.WEST);
        card.add(addBtn,    BorderLayout.SOUTH);
        return card;
    }

    private void addToCart(int id, String name, double price) {
        cart.merge(id, new Object[]{name, price, 1},
            (old, v) -> { old[2] = (int) old[2] + 1; return old; });
        rebuildCartUI();
    }

    private void rebuildCartUI() {
        while (cartPanel.getComponentCount() > 2)
            cartPanel.remove(2);

        double total = 0;
        for (Map.Entry<Integer, Object[]> e : cart.entrySet()) {
            int    id    = e.getKey();
            String name  = (String) e.getValue()[0];
            double price = (double) e.getValue()[1];
            int    qty   = (int)    e.getValue()[2];
            total += price * qty;

            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(Theme.PANEL);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

            JLabel info = new JLabel(name + " × " + qty + "   $" + String.format("%.2f", price * qty));
            info.setForeground(Theme.TEXT);
            info.setFont(Theme.FONT_SMALL);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
            btns.setBackground(Theme.PANEL);
            JButton minus = new JButton("-");
            JButton plus  = new JButton("+");
            JButton rem   = new JButton("✕");
            for (JButton b : new JButton[]{minus, plus, rem}) {
                b.setFont(Theme.FONT_SMALL);
                b.setBackground(Theme.CARD);
                b.setForeground(Theme.TEXT);
                b.setBorderPainted(false);
                b.setFocusPainted(false);
                b.setPreferredSize(new Dimension(28, 22));
            }
            minus.addActionListener(ev -> {
                int q = (int) cart.get(id)[2];
                if (q <= 1) cart.remove(id); else cart.get(id)[2] = q - 1;
                rebuildCartUI();
            });
            plus.addActionListener(ev  -> { cart.get(id)[2] = (int) cart.get(id)[2] + 1; rebuildCartUI(); });
            rem.addActionListener(ev   -> { cart.remove(id); rebuildCartUI(); });
            btns.add(minus); btns.add(plus); btns.add(rem);

            row.add(info, BorderLayout.CENTER);
            row.add(btns, BorderLayout.EAST);
            cartPanel.add(row);
        }

        cartTotalLabel.setText("Нийт: $" + String.format("%.2f", total));
        cartPanel.revalidate();
        cartPanel.repaint();
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Таны сагс хоосон байна.", "Хоосон сагс", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringBuilder items = new StringBuilder();
        for (Map.Entry<Integer, Object[]> e : cart.entrySet()) {
            if (items.length() > 0) items.append(",");
            items.append(e.getKey()).append(":").append(e.getValue()[2]);
        }
        String note = noteArea.getText().trim().replace("|", " ").replace("~", " ");
        String cmd  = "PLACE_ORDER|" + userId + "|" + note + "|" + items;

        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send(cmd);
            }
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        String[] p      = resp.split("\\|");
                        double charged  = Double.parseDouble(p[2]);
                        cart.clear();
                        noteArea.setText("");
                        rebuildCartUI();
                        parent.updateBalance(parent.getBalance() - charged);
                        JOptionPane.showMessageDialog(OrderPanel.this,
                            "Захиалга #" + p[1] + " өгөгдлөө!\nНийт дүн: $" + String.format("%.2f", charged),
                            "Захиалга амжилттай ✓", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(OrderPanel.this,
                            resp.split("\\|", 2)[1], "Захиалга амжилтгүй", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }
}
