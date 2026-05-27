package pos.server.handler;

import pos.server.db.Database;
import java.sql.*;

public class MenuHandler {

    public String getMenu() throws SQLException {
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                "SELECT mi.id, mi.name, mi.description, mi.price, mi.available, " +
                "cat.id AS cat_id, cat.name AS cat_name " +
                "FROM menu_items mi JOIN categories cat ON cat.id = mi.category_id " +
                "ORDER BY cat.sort_order, mi.name")) {
            StringBuilder sb = new StringBuilder("OK");
            while (rs.next()) {
                sb.append("|")
                  .append(rs.getInt("id")).append("~")
                  .append(rs.getString("name")).append("~")
                  .append(rs.getString("description") == null ? "" : rs.getString("description")).append("~")
                  .append(rs.getBigDecimal("price")).append("~")
                  .append(rs.getInt("available")).append("~")
                  .append(rs.getInt("cat_id")).append("~")
                  .append(rs.getString("cat_name"));
            }
            return sb.toString();
        }
    }

    public String getCategories() throws SQLException {
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                "SELECT id, name FROM categories ORDER BY sort_order")) {
            StringBuilder sb = new StringBuilder("OK");
            while (rs.next()) {
                sb.append("|").append(rs.getInt("id"))
                  .append("~").append(rs.getString("name"));
            }
            return sb.toString();
        }
    }
}
