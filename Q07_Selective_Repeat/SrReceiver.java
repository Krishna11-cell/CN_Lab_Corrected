import java.io.*;
import java.net.*;
import java.util.*;
 
/**
 * Experiment 7 - Selective Repeat receiver. Buffers out-of-order frames,
 * acknowledges every frame individually and delivers data in order.
 * Usage: java SrReceiver [port] [frameLoss] [ackLoss]
 */
public class SrReceiver {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6003;
        double frameLoss = args.length > 1 ? Double.parseDouble(args[1]) : 0.25;
        double ackLoss = args.length > 2 ? Double.parseDouble(args[2]) : 0.10;
        Random rnd = new Random();
 
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[RX] Selective Repeat receiver on port " + port);
            try (Socket s = server.accept()) {
                DataInputStream in = new DataInputStream(s.getInputStream());
                DataOutputStream out = new DataOutputStream(s.getOutputStream());
 
                int modulus = in.readInt();
                int window = modulus / 2;
                System.out.println("[RX] sequence space " + modulus + ", receive window " + window);
 
                int rcvBase = 0;
                Map<Integer, String> buffer = new HashMap<>();
 
                while (true) {
                    int seq = in.readInt();
                    String data = in.readUTF();
                    if (seq == -1) {
                        System.out.println("[RX] sender finished, " + rcvBase + " frames delivered in order");
                        break;
                    }
                    if (rnd.nextDouble() < frameLoss) {
                        System.out.println("[RX] frame seq=" + seq + " LOST in channel");
                        continue;
                    }
 
                    boolean ack = false;
                    for (int k = rcvBase; k < rcvBase + window; k++) {
                        if (k % modulus == seq) {                         // inside the receive window
                            if (buffer.putIfAbsent(k, data) == null)
                                System.out.println("[RX] frame #" + k + " (seq " + seq + ") buffered");
                            else
                                System.out.println("[RX] frame #" + k + " already buffered");
                            ack = true;
                            break;
                        }
                    }
                    if (!ack) {
                        for (int k = Math.max(0, rcvBase - window); k < rcvBase; k++) {
                            if (k % modulus == seq) {                     // old frame whose ACK was lost
                                System.out.println("[RX] frame seq=" + seq + " is a repeat, re-ACKing");
                                ack = true;
                                break;
                            }
                        }
                    }
                    if (ack) {
                        if (rnd.nextDouble() < ackLoss) {
                            System.out.println("[RX]   ACK " + seq + " lost in channel");
                        } else {
                            out.writeInt(seq);
                            out.flush();
                            System.out.println("[RX]   ACK " + seq + " sent");
                        }
                    }
                    while (buffer.containsKey(rcvBase)) {
                        System.out.println("[RX]   >> delivered to application: " + buffer.remove(rcvBase)
                                + "   (window base -> " + (rcvBase + 1) + ")");
                        rcvBase++;
                    }
                }
            }
        }
    }
}
