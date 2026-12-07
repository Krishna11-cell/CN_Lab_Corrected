import java.io.*;
import java.net.*;
import java.util.Scanner;
 
/**
 * Experiment 5 - Stop-and-Wait (1-bit sliding window) sender.
 * Usage: java SawSender [host] [port]
 */
public class SawSender {
    static final int TIMEOUT_MS = 2000;
 
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6001;
        Scanner sc = new Scanner(System.in);
 
        try (Socket s = new Socket(host, port)) {
            s.setSoTimeout(TIMEOUT_MS);
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
 
            int seq = 0, delivered = 0, transmissions = 0;
            while (true) {
                System.out.print("\nMessage to send (EXIT to quit): ");
                if (!sc.hasNextLine()) break;
                String msg = sc.nextLine().trim();
                if (msg.isEmpty()) continue;
                if (msg.equalsIgnoreCase("EXIT")) {
                    out.writeInt(-1);
                    out.writeUTF("EXIT");
                    out.flush();
                    break;
                }
 
                boolean acked = false;
                while (!acked) {
                    transmissions++;
                    System.out.println("[TX] sending seq=" + seq + " data=\"" + msg + "\"  (timer started)");
                    out.writeInt(seq);
                    out.writeUTF(msg);
                    out.flush();
 
                    long deadline = System.currentTimeMillis() + TIMEOUT_MS;
                    try {
                        while (!acked) {
                            s.setSoTimeout((int) Math.max(1, deadline - System.currentTimeMillis()));
                            int ack = in.readInt();
                            if (ack == seq) {
                                System.out.println("[TX] ACK " + ack + " received, timer stopped");
                                acked = true;
                            } else {
                                System.out.println("[TX] stale ACK " + ack + " ignored");
                            }
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("[TX] TIMEOUT -> retransmitting seq=" + seq);
                    }
                }
                delivered++;
                seq ^= 1;
            }
            System.out.println("\nSummary: " + delivered + " messages delivered using "
                    + transmissions + " transmissions (" + (transmissions - delivered) + " retransmissions)");
        }
    }
}
