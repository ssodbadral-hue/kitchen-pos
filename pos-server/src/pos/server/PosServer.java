package pos.server;

import pos.server.db.Database;
import java.io.*;
import java.net.*;
import java.util.Properties;
import java.util.concurrent.*;

public class PosServer {

    private static int PORT = 9092;

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        File f = new File("server.properties");
        if (f.exists()) props.load(new FileInputStream(f));

        PORT = Integer.parseInt(props.getProperty("server.port", "9092"));

        Database.init(
            props.getProperty("db.host",     "localhost"),
            props.getProperty("db.port",     "3306"),
            props.getProperty("db.name",     "kitchen_pos"),
            props.getProperty("db.user",     "pos_user"),
            props.getProperty("db.password", "pos1234")
        );

        System.out.println("[POS Server] Starting on port " + PORT);
        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket ss = new ServerSocket(PORT)) {
            System.out.println("[POS Server] Ready. Waiting for connections...");
            while (true) {
                Socket client = ss.accept();
                System.out.println("[POS Server] Client connected: " + client.getInetAddress());
                pool.submit(new ClientHandler(client));
            }
        }
    }
}
