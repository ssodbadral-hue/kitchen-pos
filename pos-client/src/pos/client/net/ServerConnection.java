package pos.client.net;

import java.io.*;
import java.net.*;
import java.util.Properties;

/**
 * Singleton TCP connection to the POS server.
 * All server communication goes through send().
 */
public class ServerConnection {

    private static ServerConnection instance;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private ServerConnection() {}

    public static ServerConnection getInstance() {
        if (instance == null) instance = new ServerConnection();
        return instance;
    }

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        in  = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
    }

    public synchronized String send(String command) {
        try {
            out.println(command);
            return in.readLine();
        } catch (Exception e) {
            return "ERR|" + e.getMessage();
        }
    }

    public static ServerConnection fromProperties() throws IOException {
        Properties props = new Properties();
        File f = new File("client.properties");
        if (f.exists()) props.load(new FileInputStream(f));
        String host = props.getProperty("server.host", "localhost");
        int    port = Integer.parseInt(props.getProperty("server.port", "9092"));
        ServerConnection conn = getInstance();
        conn.connect(host, port);
        return conn;
    }

    public boolean isConnected() {
        return socket != null && !socket.isClosed() && socket.isConnected();
    }
}
