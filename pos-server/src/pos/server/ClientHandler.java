package pos.server;

import pos.server.handler.*;
import java.io.*;
import java.net.*;

/**
 * Each connected client gets one ClientHandler thread.
 * Protocol: newline-delimited text commands.
 * Request:  CMD|arg1|arg2|...
 * Response: OK|data  or  ERR|message
 */
public class ClientHandler implements Runnable {

    private final Socket socket;

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try (BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream(),  "UTF-8"));
             PrintWriter   out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {

            AuthHandler    auth    = new AuthHandler();
            UserHandler    user    = new UserHandler();
            MenuHandler    menu    = new MenuHandler();
            OrderHandler   order   = new OrderHandler();
            StaffHandler   staff   = new StaffHandler();
            AdminHandler   admin   = new AdminHandler();

            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                String cmd = parts[0].toUpperCase();
                String response;
                try {
                    response = switch (cmd) {
                        // ── Auth ──────────────────────────────────────────
                        case "LOGIN_USER"  -> auth.loginUser(parts);
                        case "LOGIN_STAFF" -> auth.loginStaff(parts);
                        case "REGISTER"    -> auth.registerUser(parts);

                        // ── User ──────────────────────────────────────────
                        case "GET_BALANCE"   -> user.getBalance(parts);
                        case "DEPOSIT"       -> user.deposit(parts);
                        case "GET_MY_ORDERS" -> user.getMyOrders(parts);

                        // ── Menu ──────────────────────────────────────────
                        case "GET_MENU"       -> menu.getMenu();
                        case "GET_CATEGORIES" -> menu.getCategories();

                        // ── Order ─────────────────────────────────────────
                        case "PLACE_ORDER"  -> order.placeOrder(parts);
                        case "CANCEL_ORDER" -> order.cancelOrder(parts);

                        // ── Staff ─────────────────────────────────────────
                        case "GET_ACTIVE_ORDERS" -> staff.getActiveOrders();
                        case "CONFIRM_ORDER"     -> staff.confirmOrder(parts);
                        case "MARK_READY"        -> staff.markReady(parts);
                        case "COMPLETE_ORDER"    -> staff.completeOrder(parts);

                        // ── Admin ─────────────────────────────────────────
                        case "GET_ALL_ORDERS"    -> admin.getAllOrders(parts);
                        case "ADD_MENU_ITEM"     -> admin.addMenuItem(parts);
                        case "UPDATE_MENU_ITEM"  -> admin.updateMenuItem(parts);
                        case "DELETE_MENU_ITEM"  -> admin.deleteMenuItem(parts);
                        case "TOGGLE_ITEM"       -> admin.toggleItem(parts);
                        case "ADD_CATEGORY"      -> admin.addCategory(parts);
                        case "DELETE_CATEGORY"   -> admin.deleteCategory(parts);
                        case "GET_ALL_USERS"     -> admin.getAllUsers(parts);
                        case "ADD_STAFF"         -> admin.addStaff(parts);
                        case "GET_ALL_STAFF"     -> admin.getAllStaff(parts);
                        case "DELETE_STAFF"      -> admin.deleteStaff(parts);

                        default -> "ERR|Unknown command: " + cmd;
                    };
                } catch (Exception e) {
                    response = "ERR|" + e.getMessage();
                    e.printStackTrace();
                }
                out.println(response);
            }
        } catch (IOException e) {
            System.out.println("[ClientHandler] Disconnected: " + e.getMessage());
        }
    }
}
