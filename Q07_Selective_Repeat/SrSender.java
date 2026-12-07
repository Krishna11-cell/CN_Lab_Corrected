import java.io.*;
import java.net.*;
 
/**
 * Experiment 7 - Selective Repeat sender. Every frame owns its own timer and only
 * the frame whose timer expires is retransmitted. Window size = 2^(m-1).
 * Usage: java SrSender [m] [totalFrames] [host] [port]
 */
public class SrSender {
    static final int TIMEOUT_MS = 1500;
    static final int POLL_MS = 100;
 
    public static void main(String[] args) throws Exception {
        int m = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        int total = args.length > 1 ? Integer.parseInt(args[1]) : 12;
        String host = args.length > 2 ? args[2] : "localhost";
        int port = args.length > 3 ? Integer.parseInt(args[3]) : 6003;
 
        int modulus = 1 << m;
        int window = modulus / 2;
        System.out.println("m = " + m + "  sequence numbers 0.." + (modulus - 1) + "  window size = " + window);
 
        try (Socket s = new Socket(host, port)) {
            s.setSoTimeout(POLL_MS);
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
            out.writeInt(modulus);
            out.flush();
 
            boolean[] acked = new boolean[total];
            long[] sentAt = new long[total];
            int base = 0, next = 0, transmissions = 0;
 
            while (base < total) {
                while (next < base + window && next < total) {
                    send(out, next, modulus, "sending");
                    sentAt[next] = System.currentTimeMillis();
                    transmissions++;
                    next++;
                }
                try {
                    int ack = in.readInt();
                    int abs = -1;
                    for (int k = base; k < next; k++)
                        if (k % modulus == ack) { abs = k; break; }
                    if (abs >= 0 && !acked[abs]) {
                        acked[abs] = true;
                        System.out.println("[TX] ACK " + ack + " -> frame #" + abs + " confirmed");
                        while (base < total && acked[base]) base++;
                        System.out.println("[TX]    window base is now " + base);
                    } else {
                        System.out.println("[TX] repeated/old ACK " + ack + " ignored");
                    }
                } catch (SocketTimeoutException e) {
                    // just poll the timers
                }
                long now = System.currentTimeMillis();
                for (int k = base; k < next; k++) {
                    if (!acked[k] && now - sentAt[k] >= TIMEOUT_MS) {
                        System.out.println("[TX] TIMEOUT for frame #" + k);
                        send(out, k, modulus, "RESENDING only");
                        sentAt[k] = now;
                        transmissions++;
                    }
                }
            }
            out.writeInt(-1);
            out.writeUTF("END");
            out.flush();
            System.out.println("\nAll " + total + " frames delivered with " + transmissions
                    + " transmissions (" + (transmissions - total) + " retransmitted).");
        }
    }
 
    static void send(DataOutputStream out, int abs, int modulus, String verb) throws IOException {
        System.out.println("[TX] " + verb + " frame #" + abs + "  seq=" + (abs % modulus));
        out.writeInt(abs % modulus);
        out.writeUTF("Packet-" + abs);
        out.flush();
    }
}
