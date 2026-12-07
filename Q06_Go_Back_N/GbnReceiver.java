import java.io.*;
import java.net.*;
import java.util.Random;
 
/**
 * Experiment 6 - Go-Back-N receiver. Accepts only the next expected frame,
 * discards everything else and answers with a cumulative ACK.
 * Usage: java GbnReceiver [port] [frameLoss] [ackLoss]
 */
public class GbnReceiver {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6002;
        double frameLoss = args.length > 1 ? Double.parseDouble(args[1]) : 0.20;
        double ackLoss = args.length > 2 ? Double.parseDouble(args[2]) : 0.10;
        Random rnd = new Random();
 
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[RX] Go-Back-N receiver on port " + port);
            try (Socket s = server.accept()) {
                DataInputStream in = new DataInputStream(s.getInputStream());
                DataOutputStream out = new DataOutputStream(s.getOutputStream());
 
                int modulus = in.readInt();
                System.out.println("[RX] sequence space = " + modulus + " (0.." + (modulus - 1) + ")");
                int expected = 0;                       // absolute index of next in-order frame
 
                while (true) {
                    int seq = in.readInt();
                    String data = in.readUTF();
                    if (seq == -1) {
                        System.out.println("[RX] sender finished, " + expected + " frames delivered");
                        break;
                    }
                    if (rnd.nextDouble() < frameLoss) {
                        System.out.println("[RX] frame seq=" + seq + " LOST in channel");
                        continue;
                    }
                    int ackSeq;
                    if (seq == expected % modulus) {
                        System.out.println("[RX] frame seq=" + seq + " (" + data + ") accepted");
                        expected++;
                        ackSeq = seq;
                    } else {
                        System.out.println("[RX] frame seq=" + seq + " out of order (want "
                                + expected % modulus + ") -> discarded");
                        if (expected == 0) continue;     // nothing to acknowledge yet
                        ackSeq = (expected - 1) % modulus;
                    }
                    if (rnd.nextDouble() < ackLoss) {
                        System.out.println("[RX]   ACK " + ackSeq + " lost in channel");
                    } else {
                        out.writeInt(ackSeq);
                        out.flush();
                        System.out.println("[RX]   cumulative ACK " + ackSeq + " sent");
                    }
                }
            }
        }
    }
}
