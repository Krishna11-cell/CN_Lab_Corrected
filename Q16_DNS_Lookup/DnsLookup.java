import java.net.*;
import java.util.Scanner;
 
/** Experiment 16 - forward and reverse DNS resolution using the JDK resolver. */
public class DnsLookup {
 
    static void forward(String host) {
        long t0 = System.nanoTime();
        try {
            InetAddress[] all = InetAddress.getAllByName(host);
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("Forward lookup of %s (%.1f ms)%n", host, ms);
            for (InetAddress a : all)
                System.out.println("   " + (a instanceof Inet4Address ? "IPv4  " : "IPv6  ") + a.getHostAddress());
        } catch (UnknownHostException e) {
            System.out.println("Could not resolve '" + host + "': " + e.getMessage());
        }
    }
 
    static void reverse(String ip) {
        long t0 = System.nanoTime();
        try {
            InetAddress a = InetAddress.getByName(ip);
            String name = a.getCanonicalHostName();           // performs the PTR query
            double ms = (System.nanoTime() - t0) / 1e6;
            System.out.printf("Reverse lookup of %s (%.1f ms)%n", ip, ms);
            System.out.println("   " + (name.equals(ip) ? "no PTR record found" : name));
        } catch (UnknownHostException e) {
            System.out.println("'" + ip + "' is not a valid address.");
        }
    }
 
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1) Domain name -> IP address");
            System.out.println("2) IP address  -> Domain name");
            System.out.println("3) Exit");
            System.out.print("Choice: ");
            if (!sc.hasNextLine()) break;
            String c = sc.nextLine().trim();
            if (c.equals("3")) break;
            if (c.equals("1")) {
                System.out.print("Domain: ");
                forward(sc.nextLine().trim());
            } else if (c.equals("2")) {
                System.out.print("IP address: ");
                reverse(sc.nextLine().trim());
            } else System.out.println("Invalid choice.");
        }
    }
}
