package pos.server.db;

import java.sql.*;

public class Database {

    private static String url;
    private static String user;
    private static String password;

    public static void init(String host, String port, String name, String u, String pw) {
        url = "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        user = u;
        password = pw;
        // force driver load
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch (Exception ignored) {}
        System.out.println("[DB] Initialized: " + url);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
