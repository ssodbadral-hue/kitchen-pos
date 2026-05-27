package pos.server.handler;

import pos.server.db.Database;
import java.sql.*;

public class StaffHandler {

    public String getActiveOrders() throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "SELECT o.id, o.status, o.total, o.note, o.created_at, o.updated_at, " +
                "u.username, u.full_name, " +
                "GROUP_CONCAT(CONCAT(oi.item_name,'×',oi.quantity) ORDER BY oi.id SEPARATOR ', ') AS items " +
                "FROM orders o " +
                "JOIN users u ON u.id = o.user_id " +
                "LEFT JOIN order_items oi ON oi.order_id = o.id " +
                "WHERE o.status IN ('pending','confirmed','ready') " +
                "GROUP BY o.id ORDER BY o.created_at ASC")) {
            ResultSet rs = s.executeQuery();
            StringBuilder sb = new StringBuilder("OK");
            while (rs.next()) {
                sb.append("|")
                  .append(rs.getInt("id")).append("~")
                  .append(rs.getString("status")).append("~")
                  .append(rs.getBigDecimal("total")).append("~")
                  .append(rs.getString("note") == null ? "" : rs.getString("note")).append("~")
                  .append(rs.getString("created_at")).append("~")
                  .append(rs.getString("username")).append("~")
                  .append(rs.getString("full_name")).append("~")
                  .append(rs.getString("items") == null ? "" : rs.getString("items")).append("~")
                  .append(rs.getString("updated_at"));
            }
            return sb.toString();
        }
    }

    public String confirmOrder(String[] p) throws SQLException {
        return updateStatus(Integer.parseInt(p[1]), "pending", "confirmed");
    }

    public String markReady(String[] p) throws SQLException {
        return updateStatus(Integer.parseInt(p[1]), "confirmed", "ready");
    }

    public String completeOrder(String[] p) throws SQLException {
        return updateStatus(Integer.parseInt(p[1]), "ready", "completed");
    }

    private String updateStatus(int orderId, String from, String to) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "UPDATE orders SET status=? WHERE id=? AND status=?")) {
            s.setString(1, to);
            s.setInt(2, orderId);
            s.setString(3, from);
            int rows = s.executeUpdate();
            if (rows == 0) return "ERR|Захиалга хүлээгдэж буй статуст байхгүй (" + from + ")";
            return "OK";
        }
    }
}
