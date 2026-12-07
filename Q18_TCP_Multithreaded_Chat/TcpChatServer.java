import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
 
/**
 * Experiment 18 - multithreaded TCP chat server (one thread per client).
 * Commands from clients:  /list   /msg <user> <text>   /quit
 * Usage: java TcpChatServer [port]
 */
public class TcpChatServer {
    static final Map<String, PrintWriter> users = new ConcurrentHashMap<>();
 
    static void broadcast(String text, String except) {
        for (Map.Entry<String, PrintWriter> e : users.entrySet())
            if (!e.getKey().equals(except)) e.getValue().println(text);
    }
 
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6018;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Chat server running on port " + port);
            while (true) {
                Socket s = server.accept();
                new Thread(() -> handle(s), "client-" + s.getPort()).start();
            }
        }
    }
 
    static void handle(Socket s) {
        String name = null;
        try (s;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
 
            out.println("Welcome! Enter your nickname:");
            while (true) {
                name = in.readLine();
                if (name == null) return;
                name = name.trim();
                if (name.isEmpty() || name.contains(" ")) out.println("Nickname must be one word, try again:");
                else if (users.putIfAbsent(name, out) != null) out.println("'" + name + "' is taken, try again:");
                else break;
            }
            System.out.println("[+] " + name + " joined (" + users.size() + " online)");
            out.println("Hello " + name + "! Commands: /list  /msg <user> <text>  /quit");
            broadcast("*** " + name + " joined the chat ***", name);
 
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.equals("/quit")) break;
                if (line.equals("/list")) {
                    out.println("Online: " + String.join(", ", new TreeSet<>(users.keySet())));
                } else if (line.startsWith("/msg ")) {
                    String[] p = line.split("\\s+", 3);
                    PrintWriter target = p.length == 3 ? users.get(p[1]) : null;
                    if (target == null) out.println("Usage: /msg <online user> <text>");
                    else {
                        target.println("[private] " + name + ": " + p[2]);
                        out.println("[private to " + p[1] + "] " + p[2]);
                    }
                } else {
                    System.out.println(name + ": " + line);
                    broadcast(name + ": " + line, name);
                }
            }
        } catch (IOException ignored) {
        } finally {
            if (name != null && users.remove(name) != null) {
                System.out.println("[-] " + name + " left (" + users.size() + " online)");
                broadcast("*** " + name + " left the chat ***", name);
            }
        }
    }
}
