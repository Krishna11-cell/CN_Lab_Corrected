import java.io.*;
import java.net.*;
import java.util.Scanner;
 
/** Experiment 18 - TCP chat client: one thread prints incoming text while main reads the keyboard. */
public class TcpChatClient {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6018;
 
        try (Socket s = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {
 
            Thread listener = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) System.out.println(line);
                } catch (IOException ignored) {
                }
                System.out.println("[connection closed]");
            });
            listener.setDaemon(true);
            listener.start();
 
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                out.println(line);
                if (line.trim().equals("/quit")) break;
            }
            Thread.sleep(300);
        }
    }
}
