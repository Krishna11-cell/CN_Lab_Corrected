import java.io.*;
import java.net.*;
 
/**
 * Experiment 6 - Go-Back-N sender.
 * m = number of sequence bits, window = 2^m - 1, one timer for the oldest unacked frame.
 * Usage: java GbnSender [m] [totalFrames] [host] [port]
 */
public class GbnSender {
    static final int TIMEOUT_MS = 1500;
    static final int POLL_MS = 100;
 
    public static void main(String[] args) throws Exception {
        int m = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        int total = args.length > 1 ? Integer.parseInt(args[1]) : 12;
        String host = args.length > 2 ? args[2] : "localhost";
        int port = args.length > 3 ? Integer.parseInt(args[3]) : 6002;
 
        int modulus = 1 << m;
        int window = modulus - 1;
        System.out.println("m = " + m + "  sequence numbers 0.." + (modulus - 1) + "  window size = " + window);
 
        try (Socket s = new Socket(host, port)) {
            s.setSoTimeout(POLL_MS);
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
            out.writeInt(modulus);
            out.flush();
 
            int base = 0, next = 0, transmissions = 0;
            long timerStart = 0;
 
            while (base < total) {
                // fill the window
                while (next < base + window && next < total) {
                    send(out, next, modulus);
                    transmissions++;
                    if (base == next) timerStart = System.currentTimeMillis();
                    next++;
                }
                // wait briefly for a cumulative ACK
                try {
                    int ack = in.readInt();
                    int abs = -1;
                    for (int k = base; k < next; k++)
                        if (k % modulus == ack) { abs = k; break; }
                    if (abs >= 0) {
                        System.out.println("[TX] ACK " + ack + " -> frames up to #" + abs
                                + " confirmed, window slides to base=" + (abs + 1));
                        base = abs + 1;
                        timerStart = System.currentTimeMillis();
                    } else {
                        System.out.println("[TX] old ACK " + ack + " ignored");
                    }
                } catch (SocketTimeoutException e) {
                    // fall through to the timer check
                }
                if (base < next && System.currentTimeMillis() - timerStart >= TIMEOUT_MS) {
                    System.out.println("[TX] TIMEOUT on frame #" + base + " -> go back, resend #" + base + ".." + (next - 1));
                    for (int k = base; k < next; k++) {
                        send(out, k, modulus);
                        transmissions++;
                    }
                    timerStart = System.currentTimeMillis();
                }
            }
            out.writeInt(-1);
            out.writeUTF("END");
            out.flush();
            System.out.println("\nAll " + total + " frames delivered with " + transmissions
                    + " transmissions (" + (transmissions - total) + " retransmitted).");
        }
    }
 
    static void send(DataOutputStream out, int abs, int modulus) throws IOException {
        System.out.println("[TX] sending frame #" + abs + "  seq=" + (abs % modulus));
        out.writeInt(abs % modulus);
        out.writeUTF("Packet-" + abs);
        out.flush();
    }
}
