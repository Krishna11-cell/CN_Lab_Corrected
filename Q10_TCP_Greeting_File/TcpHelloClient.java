import java.io.*;
import java.net.*;
import java.nio.file.*;
 
/**
 * Experiment 10 - TCP client: says hello, then uploads a file.
 * Usage: java TcpHelloClient <file> [host] [port]
 */
public class TcpHelloClient {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java TcpHelloClient <file> [host] [port]");
            return;
        }
        Path file = Paths.get(args[0]);
        String host = args.length > 1 ? args[1] : "localhost";
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 6010;
 
        try (Socket s = new Socket(host, port)) {
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
 
            out.writeUTF("Hello server, this is " + System.getProperty("user.name"));
            System.out.println("Server says : " + in.readUTF());
 
            long size = Files.size(file);
            out.writeUTF(file.getFileName().toString());
            out.writeLong(size);
            try (InputStream data = Files.newInputStream(file)) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = data.read(buf)) > 0) out.write(buf, 0, n);
            }
            out.flush();
            System.out.println("Server says : " + in.readUTF());
        }
    }
}
