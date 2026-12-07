import java.io.*;
import java.net.*;
import java.nio.file.*;
 
/**
 * Experiment 10 - TCP server: greets the client, then stores an uploaded file.
 * Protocol: UTF greeting -> UTF greeting reply -> UTF file name -> long size -> raw bytes -> UTF status
 * Usage: java TcpHelloServer [port]
 */
public class TcpHelloServer {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6010;
        Path store = Paths.get("server_store");
        Files.createDirectories(store);
 
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Server ready on port " + port + ", saving uploads to ./" + store);
            while (true) {
                try (Socket s = server.accept()) {
                    System.out.println("\nClient connected: " + s.getRemoteSocketAddress());
                    DataInputStream in = new DataInputStream(s.getInputStream());
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
 
                    System.out.println("Client says : " + in.readUTF());
                    out.writeUTF("Hello from the server, ready to receive your file.");
 
                    String name = Paths.get(in.readUTF()).getFileName().toString();   // strip any path
                    long size = in.readLong();
                    System.out.println("Receiving  : " + name + " (" + size + " bytes)");
 
                    try (OutputStream file = Files.newOutputStream(store.resolve(name))) {
                        byte[] buf = new byte[4096];
                        long left = size;
                        while (left > 0) {
                            int n = in.read(buf, 0, (int) Math.min(buf.length, left));
                            if (n < 0) throw new EOFException("connection closed early");
                            file.write(buf, 0, n);
                            left -= n;
                        }
                    }
                    out.writeUTF("STORED " + name + " (" + size + " bytes)");
                    System.out.println("File saved : " + store.resolve(name));
                } catch (IOException e) {
                    System.out.println("Session error: " + e.getMessage());
                }
            }
        }
    }
}
