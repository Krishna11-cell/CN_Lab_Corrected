import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.Arrays;
import java.util.zip.CRC32;
 
/**
 * Experiment 13 - UDP file sender (script, text, audio, video - any file).
 * Every datagram is acknowledged; no ACK within 400 ms means resend.
 * Usage: java UdpFileClient <file> [host] [port]
 */
public class UdpFileClient {
    static final byte META = 1, DATA = 2, END = 3, ACK = 4;
    static final int CHUNK = 1024, TIMEOUT = 400, MAX_TRIES = 15;
    static int resends = 0;
 
    static void sendReliable(DatagramSocket sock, byte[] msg, SocketAddress to, int ackSeq) throws IOException {
        DatagramPacket out = new DatagramPacket(msg, msg.length, to);
        byte[] rb = new byte[16];
        for (int attempt = 1; attempt <= MAX_TRIES; attempt++) {
            sock.send(out);
            long deadline = System.currentTimeMillis() + TIMEOUT;
            try {
                while (true) {
                    sock.setSoTimeout((int) Math.max(1, deadline - System.currentTimeMillis()));
                    DatagramPacket in = new DatagramPacket(rb, rb.length);
                    sock.receive(in);
                    ByteBuffer bb = ByteBuffer.wrap(in.getData(), 0, in.getLength());
                    if (bb.get() == ACK && bb.getInt() == ackSeq) return;
                }
            } catch (SocketTimeoutException e) {
                resends++;
            }
        }
        throw new IOException("server not responding");
    }
 
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java UdpFileClient <file> [host] [port]");
            return;
        }
        Path path = Paths.get(args[0]);
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 6013;
        byte[] all = Files.readAllBytes(path);
        CRC32 crc = new CRC32();
        crc.update(all);
        SocketAddress server = new InetSocketAddress(host, port);
 
        try (DatagramSocket sock = new DatagramSocket()) {
            byte[] nameBytes = path.getFileName().toString().getBytes("UTF-8");
            ByteBuffer meta = ByteBuffer.allocate(1 + 2 + nameBytes.length + 16);
            meta.put(META).putShort((short) nameBytes.length).put(nameBytes).putLong(all.length).putLong(crc.getValue());
            sendReliable(sock, meta.array(), server, -1);
            System.out.println("Sending " + path.getFileName() + " (" + all.length + " bytes) to " + host + ":" + port);
 
            int seq = 0;
            for (int off = 0; off < all.length; off += CHUNK, seq++) {
                int len = Math.min(CHUNK, all.length - off);
                ByteBuffer d = ByteBuffer.allocate(1 + 4 + 2 + len);
                d.put(DATA).putInt(seq).putShort((short) len).put(Arrays.copyOfRange(all, off, off + len));
                sendReliable(sock, d.array(), server, seq);
                if (seq % 50 == 0) System.out.println("  chunk " + seq + " acknowledged");
            }
            sendReliable(sock, new byte[]{END}, server, -2);
            System.out.println("Done: " + seq + " chunks sent, " + resends + " retransmissions.");
        }
    }
}
