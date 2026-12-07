import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
 
/**
 * Experiment 19 - multithreaded UDP chat server.
 * One thread receives datagrams; a worker pool processes them, so a slow job never blocks reception.
 * Wire format (text):  JOIN|name   MSG|name|text   LIST|name   LEAVE|name
 * Usage: java UdpChatServer [port]
 */
public class UdpChatServer {
    static final Map<String, SocketAddress> users = new ConcurrentHashMap<>();
    static DatagramSocket sock;
 
    static synchronized void send(String text, SocketAddress to) {
        try {
            byte[] b = text.getBytes(StandardCharsets.UTF_8);
            sock.send(new DatagramPacket(b, b.length, to));
        } catch (Exception ignored) {
        }
    }
 
    static void broadcast(String text, String except) {
        users.forEach((n, addr) -> {
            if (!n.equals(except)) send(text, addr);
        });
    }
 
    static void process(String msg, SocketAddress from) {
        String[] p = msg.split("\\|", 3);
        switch (p[0]) {
            case "JOIN":
                if (users.putIfAbsent(p[1], from) != null) {
                    send("Nickname '" + p[1] + "' is already in use.", from);
                } else {
                    System.out.println("[+] " + p[1] + " from " + from + "  (" + users.size() + " online)");
                    send("Welcome " + p[1] + "! Commands: /list /quit", from);
                    broadcast("*** " + p[1] + " joined ***", p[1]);
                }
                break;
            case "MSG":
                if (p.length == 3 && users.containsKey(p[1])) {
                    System.out.println(p[1] + ": " + p[2]);
                    broadcast(p[1] + ": " + p[2], p[1]);
                }
                break;
            case "LIST":
                send("Online: " + String.join(", ", new TreeSet<>(users.keySet())), from);
                break;
            case "LEAVE":
                if (users.remove(p[1]) != null) {
                    System.out.println("[-] " + p[1] + " left");
                    broadcast("*** " + p[1] + " left ***", p[1]);
                }
                break;
            default:
                send("Unknown command", from);
        }
    }
 
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6019;
        sock = new DatagramSocket(port);
        ExecutorService workers = Executors.newFixedThreadPool(4);
        System.out.println("UDP chat server on port " + port);
 
        byte[] buf = new byte[2048];
        while (true) {
            DatagramPacket p = new DatagramPacket(buf, buf.length);
            sock.receive(p);
            String msg = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
            SocketAddress from = p.getSocketAddress();
            workers.submit(() -> process(msg, from));
        }
    }
}
