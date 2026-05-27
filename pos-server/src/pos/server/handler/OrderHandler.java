package pos.server.handler;

import pos.server.db.Database;
import java.math.BigDecimal;
import java.sql.*;

/**
 * PLACE_ORDER|userId|note|itemId:qty,itemId:qty,...
 * CANCEL_ORDER|userId|orderId
 */
public class OrderHandler {

    public String placeOrder(String[] p) throws SQLException {
        int userId = Integer.parseInt(p[1]);
        String note = p[2];
        String[] itemTokens = p[3].split(",");

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                // 1. Build cart and compute total
                BigDecimal total = BigDecimal.ZERO;
                int[][] items = new int[itemTokens.length][2]; // [itemId][qty]
                String[] names = new String[itemTokens.length];
                BigDecimal[] prices = new BigDecimal[itemTokens.length];

                for (int i = 0; i < itemTokens.length; i++) {
                    String[] kv = itemTokens[i].split(":");
                    items[i][0] = Integer.parseInt(kv[0]);
                    items[i][1] = Integer.parseInt(kv[1]);
                    try (PreparedStatement s = c.prepareStatement(
                            "SELECT name, price, available FROM menu_items WHERE id=?")) {
                        s.setInt(1, items[i][0]);
                        ResultSet rs = s.executeQuery();
                        if (!rs.next()) { c.rollback(); return "ERR|Зүйл олдсонгүй: " + items[i][0]; }
                        if (rs.getInt("available") == 0) { c.rollback(); return "ERR|Зүйл байхгүй байна: " + rs.getString("name"); }
                        names[i] = rs.getString("name");
                        prices[i] = rs.getBigDecimal("price");
                        total = total.add(prices[i].multiply(BigDecimal.valueOf(items[i][1])));
                    }
                }

                // 2. Check balance — FOR UPDATE locks the row so concurrent orders can't overdraw
                try (PreparedStatement s = c.prepareStatement("SELECT balance FROM users WHERE id=? FOR UPDATE")) {
                    s.setInt(1, userId);
                    ResultSet rs = s.executeQuery();
                    rs.next();
                    BigDecimal balance = rs.getBigDecimal("balance");
                    if (balance.compareTo(total) < 0)
                        { c.rollback(); return "ERR|Үлдэгдэл хүрэлцэхгүй байна. Шаардлагатай: $" + total + ", байгаа: $" + balance; }
                }

                // 3. Deduct balance
                try (PreparedStatement s = c.prepareStatement(
                        "UPDATE users SET balance = balance - ? WHERE id=?")) {
                    s.setBigDecimal(1, total);
                    s.setInt(2, userId);
                    s.executeUpdate();
                }

                // 4. Create order
                int orderId;
                try (PreparedStatement s = c.prepareStatement(
                        "INSERT INTO orders (user_id, status, total, note) VALUES (?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    s.setInt(1, userId);
                    s.setString(2, "pending");
                    s.setBigDecimal(3, total);
                    s.setString(4, note);
                    s.executeUpdate();
                    ResultSet keys = s.getGeneratedKeys();
                    keys.next();
                    orderId = keys.getInt(1);
                }

                // 5. Insert order items
                try (PreparedStatement s = c.prepareStatement(
                        "INSERT INTO order_items (order_id, item_id, item_name, price, quantity) VALUES (?,?,?,?,?)")) {
                    for (int i = 0; i < items.length; i++) {
                        s.setInt(1, orderId);
                        s.setInt(2, items[i][0]);
                        s.setString(3, names[i]);
                        s.setBigDecimal(4, prices[i]);
                        s.setInt(5, items[i][1]);
                        s.addBatch();
                    }
                    s.executeBatch();
                }

                c.commit();
                return "OK|" + orderId + "|" + total;
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public String cancelOrder(String[] p) throws SQLException {
        // CANCEL_ORDER|userId|orderId
        int userId = Integer.parseInt(p[1]);
        int orderId = Integer.parseInt(p[2]);

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                // FOR UPDATE locks the row so two simultaneous cancels can't double-refund
                BigDecimal total;
                try (PreparedStatement s = c.prepareStatement(
                        "SELECT total, status FROM orders WHERE id=? AND user_id=? FOR UPDATE")) {
                    s.setInt(1, orderId);
                    s.setInt(2, userId);
                    ResultSet rs = s.executeQuery();
                    if (!rs.next()) { c.rollback(); return "ERR|Захиалга олдсонгүй"; }
                    String status = rs.getString("status");
                    if (!status.equals("pending")) { c.rollback(); return "ERR|Энэ статустай захиалгыг цуцлах боломжгүй: " + status; }
                    total = rs.getBigDecimal("total");
                }
                // Refund
                try (PreparedStatement s = c.prepareStatement(
                        "UPDATE users SET balance = balance + ? WHERE id=?")) {
                    s.setBigDecimal(1, total);
                    s.setInt(2, userId);
                    s.executeUpdate();
                }
                // Update status
                try (PreparedStatement s = c.prepareStatement(
                        "UPDATE orders SET status='cancelled' WHERE id=?")) {
                    s.setInt(1, orderId);
                    s.executeUpdate();
                }
                c.commit();
                return "OK|$" + total + " буцаагдлаа";
            } catch (Exception e) {
                c.rollback(); throw e;
            }
        }
    }
}
