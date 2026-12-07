import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Experiment 19 - UDP chat client. Usage: java UdpChatClient <nickname> [host] [port] */
public class UdpChatClient {
    static DatagramSocket sock;
    static SocketAddress server;

    static void send(String text) throws Exception {
        byte[] b = text.getBytes(StandardCharsets.UTF_8);
        sock.send(new DatagramPacket(b, b.length, server));
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java UdpChatClient <nickname> [host] [port]");
            return;
        }
        String nick = args[0];
        server = new InetSocketAddress(args.length > 1 ? args[1] : "localhost",
                args.length > 2 ? Integer.parseInt(args[2]) : 6019);
        sock = new DatagramSocket();

        // Complete registration before accepting keyboard commands. Otherwise an
        // immediate /list or MSG can be processed before JOIN by the worker pool.
        sock.setSoTimeout(5000);
        send("JOIN|" + nick);
        byte[] welcomeBuf = new byte[2048];
        DatagramPacket welcome = new DatagramPacket(welcomeBuf, welcomeBuf.length);
        sock.receive(welcome);
        String welcomeText = new String(welcome.getData(), 0, welcome.getLength(), StandardCharsets.UTF_8);
        System.out.println(welcomeText);
        if (!welcomeText.startsWith("Welcome ")) {
            sock.close();
            return;
        }
        sock.setSoTimeout(0);

        Thread listener = new Thread(() -> {
            byte[] buf = new byte[2048];
            try {
                while (true) {
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    sock.receive(p);
                    System.out.println(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
                }
            } catch (Exception ignored) {
            }
        });
        listener.setDaemon(true);
        listener.start();

        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("/quit")) {
                send("LEAVE|" + nick);
                break;
            }
            if (line.equals("/list")) send("LIST|" + nick);
            else send("MSG|" + nick + "|" + line);
        }
        Thread.sleep(300);
        sock.close();
    }
}
