import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Scanner;
 
/** Experiment 12 - TCP media client with progress meter and SHA-256 check. Usage: java MediaClient [host] [port] */
public class MediaClient {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6012;
        Path dest = Paths.get("media_downloads");
        Files.createDirectories(dest);
 
        try (Socket s = new Socket(host, port); Scanner sc = new Scanner(System.in)) {
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
 
            out.writeUTF("LIST");
            out.flush();
            int count = in.readInt();
            System.out.println("Files on server:");
            for (int i = 0; i < count; i++)
                System.out.printf("  %-28s %,12d bytes%n", in.readUTF(), in.readLong());
 
            System.out.print("\nFile to download: ");
            String name = sc.nextLine().trim();
            out.writeUTF("GET " + name);
            out.flush();
 
            if (!in.readUTF().equals("OK")) {
                System.out.println("Server does not have that file.");
            } else {
                long size = in.readLong();
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                long got = 0;
                int lastPct = -1;
                long t0 = System.nanoTime();
                try (OutputStream file = Files.newOutputStream(dest.resolve(name))) {
                    byte[] buf = new byte[8192];
                    while (got < size) {
                        int n = in.read(buf, 0, (int) Math.min(buf.length, size - got));
                        if (n < 0) throw new EOFException();
                        file.write(buf, 0, n);
                        md.update(buf, 0, n);
                        got += n;
                        int pct = size == 0 ? 100 : (int) (got * 100 / size);
                        if (pct / 10 != lastPct / 10) System.out.println("  progress " + pct + "%");
                        lastPct = pct;
                    }
                }
                String expected = in.readUTF();
                StringBuilder sb = new StringBuilder();
                for (byte b : md.digest()) sb.append(String.format("%02x", b));
                double secs = (System.nanoTime() - t0) / 1e9;
                System.out.printf("Downloaded %,d bytes in %.3f s -> %s%n", got, secs, dest.resolve(name));
                System.out.println("SHA-256 (server): " + expected);
                System.out.println("SHA-256 (local) : " + sb);
                System.out.println(expected.contentEquals(sb) ? "Integrity check PASSED" : "Integrity check FAILED");
            }
            out.writeUTF("BYE");
            out.flush();
        }
    }
}
