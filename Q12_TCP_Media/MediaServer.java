import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.stream.*;
 
/**
 * Experiment 12 - TCP media server. Serves any audio/video/binary file from a folder
 * and sends a SHA-256 fingerprint so the client can verify the download.
 * Commands: LIST | GET <name>.  Usage: java MediaServer [folder] [port]
 */
public class MediaServer {
    static String sha256(Path p) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(p)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) sb.append(String.format("%02x", b));
        return sb.toString();
    }
 
    public static void main(String[] args) throws Exception {
        Path folder = Paths.get(args.length > 0 ? args[0] : "media_share");
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6012;
        Files.createDirectories(folder);
 
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Media server on port " + port + ", sharing ./" + folder);
            while (true) {
                try (Socket s = server.accept()) {
                    System.out.println("\nClient: " + s.getRemoteSocketAddress());
                    DataInputStream in = new DataInputStream(s.getInputStream());
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
 
                    String cmd;
                    while (!(cmd = in.readUTF()).equals("BYE")) {
                        if (cmd.equals("LIST")) {
                            try (Stream<Path> st = Files.list(folder)) {
                                var files = st.filter(Files::isRegularFile).sorted().collect(Collectors.toList());
                                out.writeInt(files.size());
                                for (Path f : files) {
                                    out.writeUTF(f.getFileName().toString());
                                    out.writeLong(Files.size(f));
                                }
                            }
                        } else if (cmd.startsWith("GET ")) {
                            Path f = folder.resolve(Paths.get(cmd.substring(4)).getFileName().toString());
                            if (!Files.isRegularFile(f)) {
                                out.writeUTF("NOTFOUND");
                            } else {
                                out.writeUTF("OK");
                                long size = Files.size(f);
                                out.writeLong(size);
                                try (InputStream data = Files.newInputStream(f)) {
                                    byte[] buf = new byte[8192];
                                    int n;
                                    while ((n = data.read(buf)) > 0) out.write(buf, 0, n);
                                }
                                out.writeUTF(sha256(f));
                                System.out.println("Sent " + f.getFileName() + " (" + size + " bytes)");
                            }
                        }
                        out.flush();
                    }
                } catch (EOFException e) {
                    System.out.println("Client left.");
                } catch (IOException e) {
                    System.out.println("Session error: " + e.getMessage());
                }
            }
        }
    }
}
