import java.util.Scanner;
 
/**
 * Experiment 17 - Packet header analyser.
 * Decodes the Ethernet II, IPv4, TCP and UDP headers of a captured frame given as a hex string
 * (in Wireshark: right-click a packet -> Copy -> ...as a Hex Stream) and verifies the IPv4 checksum.
 */
public class PacketHeaderAnalyzer {
 
    // Two sample frames so the program can be demonstrated without a capture file.
    static final String SAMPLE_TCP = "001a2b3c4d5e000c29abcdef08004500004d1c464000400626cec0a801145db8d822c93a0050000003e8000007d05018faf09f370000474554202f20485454502f312e310d0a486f73743a206578616d706c652e636f6d0d0a0d0a";
    static final String SAMPLE_UDP = "001a2b3c4d5e000c29abcdef0800450000391c47400040114ca1c0a8011408080808cfdb00350025cf69beef01000001000000000000076578616d706c6503636f6d0000010001";
 
    static byte[] fromHex(String hex) {
        hex = hex.replaceAll("[^0-9a-fA-F]", "");
        byte[] b = new byte[hex.length() / 2];
        for (int i = 0; i < b.length; i++)
            b[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        return b;
    }
 
    static int u8(byte[] b, int i) { return b[i] & 0xFF; }
    static int u16(byte[] b, int i) { return (u8(b, i) << 8) | u8(b, i + 1); }
    static long u32(byte[] b, int i) { return ((long) u16(b, i) << 16) | u16(b, i + 2); }
 
    static String mac(byte[] b, int i) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < 6; k++) sb.append(String.format(k == 0 ? "%02x" : ":%02x", u8(b, i + k)));
        return sb.toString();
    }
 
    static String ip(byte[] b, int i) {
        return u8(b, i) + "." + u8(b, i + 1) + "." + u8(b, i + 2) + "." + u8(b, i + 3);
    }
 
    static void line(String field, String value) {
        System.out.printf("   %-26s : %s%n", field, value);
    }
 
    static void analyse(byte[] f) {
        if (f.length < 14) {
            System.out.println("Frame too short for an Ethernet header.");
            return;
        }
        System.out.println("\nFrame length: " + f.length + " bytes");
 
        // ---------- Ethernet II ----------
        int type = u16(f, 12);
        System.out.println("\n[ Ethernet II ]  (14 bytes)");
        line("Destination MAC", mac(f, 0));
        line("Source MAC", mac(f, 6));
        line("EtherType", String.format("0x%04x", type) + (type == 0x0800 ? " (IPv4)" : type == 0x86DD ? " (IPv6)" : type == 0x0806 ? " (ARP)" : ""));
        if (type != 0x0800) {
            System.out.println("Only IPv4 payloads are decoded by this tool.");
            return;
        }
 
        // ---------- IPv4 ----------
        int o = 14;
        int ihl = (u8(f, o) & 0x0F) * 4;
        int totalLen = u16(f, o + 2);
        int flags = u16(f, o + 6) >> 13;
        int proto = u8(f, o + 9);
        System.out.println("\n[ IPv4 ]  (" + ihl + " bytes)");
        line("Version", String.valueOf(u8(f, o) >> 4));
        line("Header length", (ihl / 4) + " words = " + ihl + " bytes");
        line("DSCP / ECN", String.format("0x%02x", u8(f, o + 1)));
        line("Total length", totalLen + " bytes");
        line("Identification", String.format("0x%04x (%d)", u16(f, o + 4), u16(f, o + 4)));
        line("Flags", String.format("0x%x", flags) + ((flags & 2) != 0 ? "  Don't Fragment" : "") + ((flags & 1) != 0 ? "  More Fragments" : ""));
        line("Fragment offset", String.valueOf(u16(f, o + 6) & 0x1FFF));
        line("Time to live", String.valueOf(u8(f, o + 8)));
        line("Protocol", proto + (proto == 6 ? " (TCP)" : proto == 17 ? " (UDP)" : proto == 1 ? " (ICMP)" : ""));
        line("Header checksum", String.format("0x%04x", u16(f, o + 10)));
        line("Source IP", ip(f, o + 12));
        line("Destination IP", ip(f, o + 16));
 
        long sum = 0;
        for (int i = o; i < o + ihl; i += 2) sum += u16(f, i);
        while ((sum >> 16) != 0) sum = (sum & 0xFFFF) + (sum >> 16);
        line("Checksum verification", (sum == 0xFFFF) ? "VALID (ones-complement sum = 0xFFFF)" : "INVALID");
 
        int t = o + ihl;                      // start of the transport header
 
        // ---------- TCP ----------
        if (proto == 6 && f.length >= t + 20) {
            int off = (u8(f, t + 12) >> 4) * 4;
            int fl = u8(f, t + 13);
            System.out.println("\n[ TCP ]  (" + off + " bytes)");
            line("Source port", String.valueOf(u16(f, t)));
            line("Destination port", String.valueOf(u16(f, t + 2)));
            line("Sequence number", String.valueOf(u32(f, t + 4)));
            line("Acknowledgement number", String.valueOf(u32(f, t + 8)));
            line("Header length", off + " bytes");
            String[] names = {"FIN", "SYN", "RST", "PSH", "ACK", "URG", "ECE", "CWR"};
            StringBuilder fs = new StringBuilder();
            for (int b = 0; b < 8; b++) if ((fl & (1 << b)) != 0) fs.append(names[b]).append(' ');
            line("Flags", String.format("0x%02x  [ %s]", fl, fs));
            line("Window size", String.valueOf(u16(f, t + 14)));
            line("Checksum", String.format("0x%04x", u16(f, t + 16)));
            line("Urgent pointer", String.valueOf(u16(f, t + 18)));
            payload(f, t + off);
        }
        // ---------- UDP ----------
        else if (proto == 17 && f.length >= t + 8) {
            System.out.println("\n[ UDP ]  (8 bytes)");
            line("Source port", String.valueOf(u16(f, t)));
            line("Destination port", String.valueOf(u16(f, t + 2)));
            line("Length", u16(f, t + 4) + " bytes (header + data)");
            line("Checksum", String.format("0x%04x", u16(f, t + 6)));
            payload(f, t + 8);
        } else {
            System.out.println("\nTransport protocol " + proto + " is not decoded by this tool.");
        }
    }
 
    static void payload(byte[] f, int start) {
        int len = Math.max(0, f.length - start);
        System.out.println("\n[ Payload ]  (" + len + " bytes)");
        if (len == 0) return;
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < f.length; i++) {
            int c = u8(f, i);
            sb.append(c >= 32 && c < 127 ? (char) c : '.');
        }
        System.out.println("   ASCII view: " + sb);
    }
 
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1) Analyse built-in TCP sample   2) Analyse built-in UDP sample");
            System.out.println("3) Paste a hex stream            0) Exit");
            System.out.print("Choice: ");
            if (!sc.hasNextLine()) break;
            String c = sc.nextLine().trim();
            if (c.equals("0")) break;
            if (c.equals("1")) analyse(fromHex(SAMPLE_TCP));
            else if (c.equals("2")) analyse(fromHex(SAMPLE_UDP));
            else if (c.equals("3")) {
                System.out.print("Hex stream: ");
                analyse(fromHex(sc.nextLine()));
            }
        }
    }
}
