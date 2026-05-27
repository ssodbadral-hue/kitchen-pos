package pos.server.handler;

import pos.server.db.Database;
import java.math.BigDecimal;
import java.sql.*;

public class AdminHandler {

    // GET_ALL_ORDERS|page(optional)
    public String getAllOrders(String[] p) throws SQLException {
        String statusFilter = p.length > 1 && !p[1].isBlank() ? p[1] : null;
        String sql = "SELECT o.id, o.status, o.total, o.note, o.created_at, " +
                     "u.username, u.full_name, " +
                     "GROUP_CONCAT(CONCAT(oi.item_name,'×',oi.quantity) ORDER BY oi.id SEPARATOR ', ') AS items " +
                     "FROM orders o " +
                     "JOIN users u ON u.id = o.user_id " +
                     "LEFT JOIN order_items oi ON oi.order_id = o.id " +
                     (statusFilter != null ? "WHERE o.status=? " : "") +
                     "GROUP BY o.id ORDER BY o.created_at DESC LIMIT 200";
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            if (statusFilter != null) s.setString(1, statusFilter);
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
                  .append(rs.getString("items") == null ? "" : rs.getString("items"));
            }
            return sb.toString();
        }
    }

    // ADD_MENU_ITEM|categoryId|name|description|price
    public String addMenuItem(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "INSERT INTO menu_items (category_id, name, description, price) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, Integer.parseInt(p[1]));
            s.setString(2, p[2]);
            s.setString(3, p[3]);
            s.setBigDecimal(4, new BigDecimal(p[4]));
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            keys.next();
            return "OK|" + keys.getInt(1);
        }
    }

    // UPDATE_MENU_ITEM|id|categoryId|name|description|price
    public String updateMenuItem(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "UPDATE menu_items SET category_id=?, name=?, description=?, price=? WHERE id=?")) {
            s.setInt(1, Integer.parseInt(p[2]));
            s.setString(2, p[3]);
            s.setString(3, p[4]);
            s.setBigDecimal(4, new BigDecimal(p[5]));
            s.setInt(5, Integer.parseInt(p[1]));
            s.executeUpdate();
            return "OK";
        }
    }

    // DELETE_MENU_ITEM|id
    public String deleteMenuItem(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement("DELETE FROM menu_items WHERE id=?")) {
            s.setInt(1, Integer.parseInt(p[1]));
            s.executeUpdate();
            return "OK";
        }
    }

    // TOGGLE_ITEM|id
    public String toggleItem(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "UPDATE menu_items SET available = 1 - available WHERE id=?")) {
            s.setInt(1, Integer.parseInt(p[1]));
            s.executeUpdate();
            return "OK";
        }
    }

    // ADD_CATEGORY|name
    public String addCategory(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "INSERT INTO categories (name, sort_order) SELECT ?,COALESCE(MAX(sort_order),0)+1 FROM categories",
                Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, p[1]);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            keys.next();
            return "OK|" + keys.getInt(1);
        }
    }

    // DELETE_CATEGORY|id
    public String deleteCategory(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement("DELETE FROM categories WHERE id=?")) {
            s.setInt(1, Integer.parseInt(p[1]));
            s.executeUpdate();
            return "OK";
        }
    }

    // GET_ALL_USERS
    public String getAllUsers(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                "SELECT id, username, full_name, balance, created_at FROM users ORDER BY id")) {
            StringBuilder sb = new StringBuilder("OK");
            while (rs.next()) {
                sb.append("|")
                  .append(rs.getInt("id")).append("~")
                  .append(rs.getString("username")).append("~")
                  .append(rs.getString("full_name")).append("~")
                  .append(rs.getBigDecimal("balance")).append("~")
                  .append(rs.getString("created_at"));
            }
            return sb.toString();
        }
    }

    // ADD_STAFF|username|password|fullName|role
    public String addStaff(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "INSERT INTO staff (username, password, full_name, role) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, p[1]);
            s.setString(2, p[2]);
            s.setString(3, p[3]);
            s.setString(4, p[4]);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            keys.next();
            return "OK|" + keys.getInt(1);
        } catch (SQLIntegrityConstraintViolationException e) {
            return "ERR|Нэвтрэх нэр аль хэдийн бүртгэгдсэн байна";
        }
    }

    // GET_ALL_STAFF
    public String getAllStaff(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                "SELECT id, username, full_name, role, created_at FROM staff ORDER BY id")) {
            StringBuilder sb = new StringBuilder("OK");
            while (rs.next()) {
                sb.append("|")
                  .append(rs.getInt("id")).append("~")
                  .append(rs.getString("username")).append("~")
                  .append(rs.getString("full_name")).append("~")
                  .append(rs.getString("role")).append("~")
                  .append(rs.getString("created_at"));
            }
            return sb.toString();
        }
    }

    // DELETE_STAFF|id
    public String deleteStaff(String[] p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement("DELETE FROM staff WHERE id=? AND username != 'admin'")) {
            s.setInt(1, Integer.parseInt(p[1]));
            int rows = s.executeUpdate();
            if (rows == 0) return "ERR|Энэ бүртгэлийг устгах боломжгүй";
            return "OK";
        }
    }
}
