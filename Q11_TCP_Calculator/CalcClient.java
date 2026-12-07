import java.io.*;
import java.net.*;
import java.util.Scanner;
 
/** Experiment 11 - TCP calculator client. Usage: java CalcClient [host] [port] */
public class CalcClient {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6011;
 
        try (Socket s = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {
 
            System.out.println("Connected to calculator at " + host + ":" + port);
            System.out.println("Arithmetic : add sub mul div mod pow  <a> <b>");
            System.out.println("Single arg : sqrt log ln  <a>");
            System.out.println("Trig (deg) : sin cos tan  <angle>");
            System.out.println("Type 'quit' to leave.\n");
 
            while (true) {
                System.out.print("calc> ");
                if (!sc.hasNextLine()) break;
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("quit")) break;
                out.println(line);
                System.out.println(in.readLine());
            }
        }
    }
}
