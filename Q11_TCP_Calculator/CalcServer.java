import java.io.*;
import java.net.*;
 
/**
 * Experiment 11 - TCP calculator server (arithmetic + trigonometric).
 * One thread per client. Request line: "<op> <a> [b]"  -> reply line with the result or an error.
 * Usage: java CalcServer [port]
 */
public class CalcServer {
 
    static String compute(String line) {
        String[] t = line.trim().split("\\s+");
        String op = t[0].toLowerCase();
        try {
            double a = Double.parseDouble(t[1]);
            double b = t.length > 2 ? Double.parseDouble(t[2]) : 0;
            double r;
            switch (op) {
                case "add": r = a + b; break;
                case "sub": r = a - b; break;
                case "mul": r = a * b; break;
                case "div":
                    if (b == 0) return "ERROR: division by zero";
                    r = a / b; break;
                case "mod": r = a % b; break;
                case "pow": r = Math.pow(a, b); break;
                case "sqrt":
                    if (a < 0) return "ERROR: sqrt of a negative number";
                    r = Math.sqrt(a); break;
                case "sin": r = Math.sin(Math.toRadians(a)); break;
                case "cos": r = Math.cos(Math.toRadians(a)); break;
                case "tan":
                    if (Math.abs(Math.cos(Math.toRadians(a))) < 1e-12) return "ERROR: tan undefined here";
                    r = Math.tan(Math.toRadians(a)); break;
                case "log": r = Math.log10(a); break;
                case "ln": r = Math.log(a); break;
                default: return "ERROR: unknown operation '" + op + "'";
            }
            return String.format("%s(%s%s) = %.6f", op, t[1], t.length > 2 ? ", " + t[2] : "", r);
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            return "ERROR: usage is  <op> <number> [number]";
        }
    }
 
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6011;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Calculator server listening on port " + port);
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    String who = s.getRemoteSocketAddress().toString();
                    System.out.println("[+] " + who);
                    try (s;
                         BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                         PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
                        String line;
                        while ((line = in.readLine()) != null) {
                            String answer = compute(line);
                            System.out.println(who + "  " + line + "  ->  " + answer);
                            out.println(answer);
                        }
                    } catch (IOException ignored) {
                    }
                    System.out.println("[-] " + who);
                }).start();
            }
        }
    }
}
