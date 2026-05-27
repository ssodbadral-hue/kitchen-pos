package pos.client.ui.admin;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class MenuManagementPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private final List<Object[]> categories = new ArrayList<>(); // [id, name]

    private static final String[] COLS = {"ID", "Ангилал", "Нэр", "Тайлбар", "Үнэ", "Боломжтой"};

    public MenuManagementPanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(Theme.BG);

        JButton addItem = Theme.successButton("+ Зүйл нэмэх");
        addItem.addActionListener(e -> showItemDialog(-1, null));

        JButton editItem = Theme.primaryButton("✏ Засах");
        editItem.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { alert("Эхлээд мөр сонгоно уу."); return; }
            int id = (int) model.getValueAt(row, 0);
            Object[] rowData = new Object[model.getColumnCount()];
            for (int c = 0; c < rowData.length; c++) rowData[c] = model.getValueAt(row, c);
            showItemDialog(id, rowData);
        });

        JButton toggleBtn = Theme.warningButton("⏸ Идэвхжүүлэх");
        toggleBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { alert("Эхлээд мөр сонгоно уу."); return; }
            int id = (int) model.getValueAt(row, 0);
            doSend("TOGGLE_ITEM|" + id);
        });

        JButton deleteBtn = Theme.dangerButton("🗑 Устгах");
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { alert("Эхлээд мөр сонгоно уу."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this,
                    "Зүйл #" + id + "-г устгах уу?",
                    "Баталгаажуулах", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                doSend("DELETE_MENU_ITEM|" + id);
            }
        });

        JButton refreshBtn = Theme.secondaryButton("↻");
        refreshBtn.addActionListener(e -> refresh());

        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 24));

        JButton addCat = Theme.secondaryButton("+ Ангилал нэмэх");
        addCat.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Ангилалын нэр:");
            if (name != null && !name.isBlank())
                doSend("ADD_CATEGORY|" + name.trim());
        });

        toolbar.add(addItem); toolbar.add(editItem); toolbar.add(toggleBtn); toolbar.add(deleteBtn);
        toolbar.add(sep); toolbar.add(addCat); toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        // "Боломжтой" баганы өнгөт renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                boolean avail = "Тийм".equals(v);
                setBackground(avail ? Theme.SUCCESS : Theme.DANGER);
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        add(Theme.darkScroll(table), BorderLayout.CENTER);
    }

    private void showItemDialog(int itemId, Object[] existing) {
        boolean isNew = itemId < 0;
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            isNew ? "Цэс нэмэх" : "Цэс засах #" + itemId, true);
        d.setSize(420, 340);
        d.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridx = 0; gbc.gridwidth = 1;

        JComboBox<String> catCombo = new JComboBox<>();
        catCombo.setBackground(Theme.CARD);
        catCombo.setForeground(Theme.TEXT);
        for (Object[] cat : categories) catCombo.addItem(cat[0] + " — " + cat[1]);

        JTextField nameField  = Theme.darkField();
        JTextField descField  = Theme.darkField();
        JTextField priceField = Theme.darkField();

        if (existing != null) {
            String catName = (String) existing[1];
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i)[1].equals(catName)) { catCombo.setSelectedIndex(i); break; }
            }
            nameField.setText((String) existing[2]);
            descField.setText((String) existing[3]);
            priceField.setText(((String) existing[4]).replace("$", ""));
        }

        gbc.gridy = 0; p.add(Theme.label("Ангилал"),   gbc);
        gbc.gridy = 1; p.add(catCombo,                 gbc);
        gbc.gridy = 2; p.add(Theme.label("Нэр"),       gbc);
        gbc.gridy = 3; p.add(nameField,                gbc);
        gbc.gridy = 4; p.add(Theme.label("Тайлбар"),   gbc);
        gbc.gridy = 5; p.add(descField,                gbc);
        gbc.gridy = 6; p.add(Theme.label("Үнэ ($)"),   gbc);
        gbc.gridy = 7; p.add(priceField,               gbc);

        JButton saveBtn = Theme.primaryButton(isNew ? "НЭМЭХ" : "ШИНЭЧЛЭХ");
        saveBtn.addActionListener(e -> {
            int catIndex = catCombo.getSelectedIndex();
            if (catIndex < 0) return;
            int    catId = (int) categories.get(catIndex)[0];
            String name  = nameField.getText().trim();
            String desc  = descField.getText().trim();
            String price = priceField.getText().trim();
            if (name.isEmpty() || price.isEmpty()) {
                alert("Бүх шаардлагатай талбарыг бөглөнө үү."); return;
            }
            String cmd = isNew
                ? "ADD_MENU_ITEM|"    + catId + "|" + sanitize(name) + "|" + sanitize(desc) + "|" + price
                : "UPDATE_MENU_ITEM|" + itemId + "|" + catId + "|" + sanitize(name) + "|" + sanitize(desc) + "|" + price;
            doSend(cmd);
            d.dispose();
        });
        gbc.gridy = 8; p.add(saveBtn, gbc);

        d.setContentPane(p);
        d.setVisible(true);
    }

    public void refresh() {
        SwingWorker<String[], Void> w = new SwingWorker<>() {
            protected String[] doInBackground() {
                String cats  = ServerConnection.getInstance().send("GET_CATEGORIES");
                String items = ServerConnection.getInstance().send("GET_MENU");
                return new String[]{cats, items};
            }
            protected void done() {
                try {
                    String[] result = get();
                    categories.clear();
                    if (result[0].startsWith("OK")) {
                        String[] ct = result[0].split("\\|");
                        for (int i = 1; i < ct.length; i++) {
                            String[] f = ct[i].split("~");
                            categories.add(new Object[]{Integer.parseInt(f[0]), f[1]});
                        }
                    }
                    model.setRowCount(0);
                    if (result[1].startsWith("OK")) {
                        String[] tokens = result[1].split("\\|");
                        for (int i = 1; i < tokens.length; i++) {
                            String[] f = tokens[i].split("~", -1);
                            model.addRow(new Object[]{
                                Integer.parseInt(f[0]), f[6], f[1], f[2],
                                "$" + f[3], "1".equals(f[4]) ? "Тийм" : "Үгүй"
                            });
                        }
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void doSend(String cmd) {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() { return ServerConnection.getInstance().send(cmd); }
            protected void done() {
                try {
                    String resp = get();
                    if (!resp.startsWith("OK")) alert(resp.split("\\|", 2)[1]);
                    refresh();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void alert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Мэдэгдэл", JOptionPane.WARNING_MESSAGE);
    }
    private String sanitize(String s) { return s.replace("|", " ").replace("~", " "); }
}
