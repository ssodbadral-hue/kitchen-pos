package pos.server.handler;

import pos.server.db.Database;
import java.sql.*;

public class AuthHandler {

    public String loginUser(String[] p) throws SQLException {
        // LOGIN_USER|username|password
        String username = p[1], password = p[2];
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "SELECT id, full_name, balance FROM users WHERE username=? AND password=?")) {
            s.setString(1, username);
            s.setString(2, password);
            ResultSet rs = s.executeQuery();
            if (rs.next()) {
                return "OK|" + rs.getInt("id") + "|" + rs.getString("full_name")
                        + "|" + rs.getBigDecimal("balance");
            }
            return "ERR|Нэвтрэх нэр эсвэл нууц үг буруу";
        }
    }

    public String loginStaff(String[] p) throws SQLException {
        // LOGIN_STAFF|username|password
        String username = p[1], password = p[2];
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "SELECT id, full_name, role FROM staff WHERE username=? AND password=?")) {
            s.setString(1, username);
            s.setString(2, password);
            ResultSet rs = s.executeQuery();
            if (rs.next()) {
                return "OK|" + rs.getInt("id") + "|" + rs.getString("full_name")
                        + "|" + rs.getString("role");
            }
            return "ERR|Ажилтны нэвтрэх мэдээлэл буруу";
        }
    }

    public String registerUser(String[] p) throws SQLException {
        // REGISTER|username|password|full_name
        String username = p[1], password = p[2], fullName = p[3];
        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                "INSERT INTO users (username, password, full_name) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, username);
            s.setString(2, password);
            s.setString(3, fullName);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            keys.next();
            return "OK|" + keys.getInt(1);
        } catch (SQLIntegrityConstraintViolationException e) {
            return "ERR|Нэвтрэх нэр аль хэдийн бүртгэгдсэн байна";
        }
    }
}
