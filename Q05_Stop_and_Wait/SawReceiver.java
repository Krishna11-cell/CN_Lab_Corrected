import java.io.*;
import java.net.*;
import java.util.Random;
 
/**
 * Experiment 5 - Stop-and-Wait (1-bit sliding window) receiver.
 * The channel is lossy on purpose: frames and ACKs are dropped at random,
 * which forces the sender through its time-out / retransmission path.
 * Usage: java SawReceiver [port] [frameLoss] [ackLoss]
 */
public class SawReceiver {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6001;
        double frameLoss = args.length > 1 ? Double.parseDouble(args[1]) : 0.20;
        double ackLoss = args.length > 2 ? Double.parseDouble(args[2]) : 0.30;
        Random rnd = new Random();
 
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[RX] listening on port " + port
                    + "  (frame loss " + (int) (frameLoss * 100) + "%, ACK loss " + (int) (ackLoss * 100) + "%)");
            try (Socket s = server.accept()) {
                System.out.println("[RX] sender connected: " + s.getRemoteSocketAddress());
                DataInputStream in = new DataInputStream(s.getInputStream());
                DataOutputStream out = new DataOutputStream(s.getOutputStream());
 
                int expected = 0;
                while (true) {
                    int seq = in.readInt();
                    String data = in.readUTF();
                    if (seq == -1) {
                        System.out.println("[RX] end-of-session frame received");
                        break;
                    }
                    System.out.println("\n[RX] frame arrived: seq=" + seq + " data=\"" + data + "\"");
 
                    if (rnd.nextDouble() < frameLoss) {
                        System.out.println("[RX] ** frame lost in the channel ** (nothing is sent back)");
                        continue;
                    }
                    if (seq == expected) {
                        System.out.println("[RX] in-order frame, delivered to application");
                        expected ^= 1;
                    } else {
                        System.out.println("[RX] duplicate (expected " + expected + "), discarded");
                    }
                    if (rnd.nextDouble() < ackLoss) {
                        System.out.println("[RX] ** ACK " + seq + " lost in the channel **");
                    } else {
                        out.writeInt(seq);
                        out.flush();
                        System.out.println("[RX] ACK " + seq + " sent");
                    }
                }
            }
        }
    }
}
