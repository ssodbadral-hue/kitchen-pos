package pos.server.handler;

import pos.server.db.Database;
import java.math.BigDecimal;
import java.sql.*;

public class UserHandler {

    public String getBalance(String[] p) throws SQLException {
        int userId = Integer.parseInt(p[1]);
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "SELECT balance FROM users WHERE id=?")) {
            s.setInt(1, userId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return "OK|" + rs.getBigDecimal("balance");
            return "ERR|Хэрэглэгч олдсонгүй";
        }
    }

    public String deposit(String[] p) throws SQLException {
        // DEPOSIT|userId|amount|note
        int userId = Integer.parseInt(p[1]);
        BigDecimal amount = new BigDecimal(p[2]);
        String note = p.length > 3 ? p[3] : "";
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return "ERR|Дүн эерэг байх ёстой";
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement upd = c.prepareStatement(
                    "UPDATE users SET balance = balance + ? WHERE id=?");
                 PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO deposits (user_id, amount, note) VALUES (?,?,?)")) {
                upd.setBigDecimal(1, amount);
                upd.setInt(2, userId);
                upd.executeUpdate();
                ins.setInt(1, userId);
                ins.setBigDecimal(2, amount);
                ins.setString(3, note);
                ins.executeUpdate();
                c.commit();
            } catch (Exception e) {
                c.rollback(); throw e;
            }
        }
        return getBalance(new String[]{"", String.valueOf(userId)});
    }

    public String getMyOrders(String[] p) throws SQLException {
        int userId = Integer.parseInt(p[1]);
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "SELECT o.id, o.status, o.total, o.note, o.created_at, " +
                "GROUP_CONCAT(CONCAT(oi.item_name,'×',oi.quantity) SEPARATOR ', ') AS items " +
                "FROM orders o " +
                "LEFT JOIN order_items oi ON oi.order_id = o.id " +
                "WHERE o.user_id=? " +
                "GROUP BY o.id ORDER BY o.created_at DESC LIMIT 50")) {
            s.setInt(1, userId);
            ResultSet rs = s.executeQuery();
            StringBuilder sb = new StringBuilder("OK");
            while (rs.next()) {
                sb.append("|").append(rs.getInt("id"))
                  .append("~").append(rs.getString("status"))
                  .append("~").append(rs.getBigDecimal("total"))
                  .append("~").append(rs.getString("note") == null ? "" : rs.getString("note"))
                  .append("~").append(rs.getString("created_at"))
                  .append("~").append(rs.getString("items") == null ? "" : rs.getString("items"));
            }
            return sb.toString();
        }
    }
}
