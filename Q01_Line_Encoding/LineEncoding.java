import java.util.Scanner;
 
/**
 * Experiment 1 - Digital line encoding visualiser.
 * Every bit is expanded into two half-bit "slots". A slot carries a level
 * (+1, 0 or -1), so every scheme can be drawn with the same renderer.
 */
public class LineEncoding {
 
    // ---------- encoders: bit string -> slot levels ----------
    static int[] unipolarNrz(String bits) {
        int[] s = new int[bits.length() * 2];
        for (int i = 0; i < bits.length(); i++) {
            int v = bits.charAt(i) == '1' ? 1 : 0;
            s[2 * i] = v;
            s[2 * i + 1] = v;
        }
        return s;
    }
 
    static int[] nrzL(String bits) {               // 1 -> +V, 0 -> -V
        int[] s = new int[bits.length() * 2];
        for (int i = 0; i < bits.length(); i++) {
            int v = bits.charAt(i) == '1' ? 1 : -1;
            s[2 * i] = v;
            s[2 * i + 1] = v;
        }
        return s;
    }
 
    static int[] nrzI(String bits) {               // level flips on every 1
        int[] s = new int[bits.length() * 2];
        int level = -1;                            // line idles at -V
        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '1') level = -level;
            s[2 * i] = level;
            s[2 * i + 1] = level;
        }
        return s;
    }
 
    static int[] polarRz(String bits) {            // pulse for first half, 0V for second half
        int[] s = new int[bits.length() * 2];
        for (int i = 0; i < bits.length(); i++) {
            s[2 * i] = bits.charAt(i) == '1' ? 1 : -1;
            s[2 * i + 1] = 0;
        }
        return s;
    }
 
    static int[] ami(String bits) {                // 0 -> 0V, 1 -> alternating +V / -V
        int[] s = new int[bits.length() * 2];
        int mark = 1;
        for (int i = 0; i < bits.length(); i++) {
            int v = 0;
            if (bits.charAt(i) == '1') {
                v = mark;
                mark = -mark;
            }
            s[2 * i] = v;
            s[2 * i + 1] = v;
        }
        return s;
    }
 
    static int[] manchester(String bits) {         // 1: low->high, 0: high->low (mid-bit)
        int[] s = new int[bits.length() * 2];
        for (int i = 0; i < bits.length(); i++) {
            boolean one = bits.charAt(i) == '1';
            s[2 * i] = one ? -1 : 1;
            s[2 * i + 1] = one ? 1 : -1;
        }
        return s;
    }
 
    static int[] diffManchester(String bits) {     // always mid-bit flip; 0 also flips at the start
        int[] s = new int[bits.length() * 2];
        int prev = -1;
        for (int i = 0; i < bits.length(); i++) {
            int first = bits.charAt(i) == '0' ? -prev : prev;
            s[2 * i] = first;
            s[2 * i + 1] = -first;
            prev = -first;
        }
        return s;
    }
 
    // ---------- renderer (plain ASCII so it prints correctly on any console) ----------
    static void draw(String title, String bits, int[] slots) {
        String[] label = {"+V | ", "0V | ", "-V | "};
        StringBuilder[] rows = new StringBuilder[3];
        for (int r = 0; r < 3; r++) rows[r] = new StringBuilder(label[r]);
 
        for (int i = 0; i < slots.length; i++) {
            int cur = 1 - slots[i];                       // level +1 -> row 0, 0 -> row 1, -1 -> row 2
            for (int r = 0; r < 3; r++) rows[r].append(r == cur ? "---" : "   ");
 
            if (i == slots.length - 1) {
                for (int r = 0; r < 3; r++) rows[r].append(' ');
                break;
            }
            int nxt = 1 - slots[i + 1];
            int lo = Math.min(cur, nxt), hi = Math.max(cur, nxt);
            for (int r = 0; r < 3; r++) {
                if (nxt == cur) rows[r].append(r == cur ? '-' : ' ');
                else rows[r].append(r >= lo && r <= hi ? '|' : ' ');   // vertical edge
            }
        }
 
        StringBuilder bitLine = new StringBuilder("     ");
        for (int i = 0; i < bits.length(); i++) bitLine.append("   ").append(bits.charAt(i)).append("    ");
 
        System.out.println("\n== " + title + " ==");
        System.out.println(bitLine);
        for (StringBuilder r : rows) System.out.println(r);
    }
 
    static boolean isBinary(String s) {
        return !s.isEmpty() && s.matches("[01]+");
    }
 
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n+--------- LINE ENCODER ---------+");
            System.out.println("| 1 Unipolar NRZ   2 Polar NRZ-L  |");
            System.out.println("| 3 Polar NRZ-I    4 Polar RZ     |");
            System.out.println("| 5 Bipolar AMI    6 Manchester   |");
            System.out.println("| 7 Diff. Manchester              |");
            System.out.println("| 8 Show all       0 Exit         |");
            System.out.println("+---------------------------------+");
            System.out.print("Choice: ");
            if (!sc.hasNextInt()) break;
            int ch = sc.nextInt();
            if (ch == 0) break;
            if (ch < 1 || ch > 8) {
                System.out.println("Invalid choice.");
                continue;
            }
            System.out.print("Bit stream (e.g. 10110010): ");
            String bits = sc.next();
            if (!isBinary(bits)) {
                System.out.println("Only 0 and 1 are allowed.");
                continue;
            }
            if (ch == 1 || ch == 8) draw("Unipolar NRZ", bits, unipolarNrz(bits));
            if (ch == 2 || ch == 8) draw("Polar NRZ-L", bits, nrzL(bits));
            if (ch == 3 || ch == 8) draw("Polar NRZ-I", bits, nrzI(bits));
            if (ch == 4 || ch == 8) draw("Polar RZ", bits, polarRz(bits));
            if (ch == 5 || ch == 8) draw("Bipolar AMI", bits, ami(bits));
            if (ch == 6 || ch == 8) draw("Manchester", bits, manchester(bits));
            if (ch == 7 || ch == 8) draw("Differential Manchester", bits, diffManchester(bits));
        }
        System.out.println("Bye.");
    }
}
