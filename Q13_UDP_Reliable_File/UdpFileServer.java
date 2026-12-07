import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.Random;
import java.util.zip.CRC32;
 
/**
 * Experiment 13 - UDP file receiver with its own reliability layer (stop-and-wait per datagram).
 * Packet types: 1 = META(name,size,crc32)  2 = DATA(seq,len,bytes)  3 = END  4 = ACK(seq)
 * Usage: java UdpFileServer [port] [dropProbability]
 */
public class UdpFileServer {
    static final byte META = 1, DATA = 2, END = 3, ACK = 4;
 
    static String category(String name) {
        String n = name.toLowerCase();
        if (n.matches(".*\\.(sh|py|js|bat|java|c|cpp)$")) return "Script / source code";
        if (n.matches(".*\\.(txt|md|csv|log)$")) return "Text";
        if (n.matches(".*\\.(mp3|wav|aac|ogg)$")) return "Audio";
        if (n.matches(".*\\.(mp4|mkv|avi|mov)$")) return "Video";
        return "Binary / other";
    }
 
    static void ack(DatagramSocket sock, DatagramPacket from, int seq) throws IOException {
        byte[] a = ByteBuffer.allocate(5).put(ACK).putInt(seq).array();
        sock.send(new DatagramPacket(a, a.length, from.getSocketAddress()));
    }
 
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6013;
        double drop = args.length > 1 ? Double.parseDouble(args[1]) : 0.10;
        Random rnd = new Random();
        Path outDir = Paths.get("udp_received");
        Files.createDirectories(outDir);
 
        try (DatagramSocket sock = new DatagramSocket(port)) {
            System.out.println("UDP file server on port " + port + " (simulated drop " + (int) (drop * 100) + "%)");
            byte[] buf = new byte[2048];
            OutputStream file = null;
            CRC32 crc = new CRC32();
            int expected = 0, dropped = 0;
            long size = 0, got = 0, wantCrc = 0;
            String name = "";
 
            while (true) {
                DatagramPacket p = new DatagramPacket(buf, buf.length);
                sock.receive(p);
                if (rnd.nextDouble() < drop) {
                    dropped++;
                    System.out.println("  (datagram dropped by simulated network)");
                    continue;
                }
                ByteBuffer bb = ByteBuffer.wrap(p.getData(), 0, p.getLength());
                byte type = bb.get();
 
                if (type == META) {
                    int nl = bb.getShort();
                    byte[] nb = new byte[nl];
                    bb.get(nb);
                    name = Paths.get(new String(nb, "UTF-8")).getFileName().toString();
                    size = bb.getLong();
                    wantCrc = bb.getLong();
                    if (file != null) file.close();
                    file = Files.newOutputStream(outDir.resolve(name));
                    crc.reset();
                    expected = 0;
                    got = 0;
                    dropped = 0;
                    System.out.println("\nIncoming: " + name + "  (" + size + " bytes, type: " + category(name) + ")");
                    ack(sock, p, -1);
                } else if (type == DATA && file != null) {
                    int seq = bb.getInt();
                    int len = bb.getShort();
                    if (seq == expected) {
                        byte[] chunk = new byte[len];
                        bb.get(chunk);
                        file.write(chunk);
                        crc.update(chunk);
                        got += len;
                        expected++;
                        if (expected % 50 == 0) System.out.println("  received " + got + " / " + size + " bytes");
                    }
                    if (seq <= expected) ack(sock, p, seq);           // new or duplicate chunk
                } else if (type == END && file != null) {
                    file.close();
                    file = null;
                    ack(sock, p, -2);
                    boolean ok = got == size && crc.getValue() == wantCrc;
                    System.out.println("Transfer finished: " + got + " bytes, " + dropped + " datagrams dropped on the way");
                    System.out.println("CRC-32 check: " + (ok ? "PASSED" : "FAILED") + "  -> saved as " + outDir.resolve(name));
                }
            }
        }
    }
}
