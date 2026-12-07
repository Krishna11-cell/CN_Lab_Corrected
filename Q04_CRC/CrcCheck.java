import java.util.Scanner;
 
/** Experiment 4 - CRC generation and verification using modulo-2 division. */
public class CrcCheck {
 
    static final String[][] PRESETS = {
            {"CRC-4  (x^4 + x + 1)", "10011"},
            {"CRC-8  (x^8 + x^2 + x + 1)", "100000111"},
            {"CRC-16 CCITT (x^16 + x^12 + x^5 + 1)", "10001000000100001"},
    };
 
    /** Long division over GF(2). Returns the remainder (generator length - 1 bits). */
    static String remainder(String bits, String gen) {
        char[] w = bits.toCharArray();
        int g = gen.length();
        for (int i = 0; i + g <= w.length; i++) {
            if (w[i] == '0') continue;
            for (int j = 0; j < g; j++)
                w[i + j] = (w[i + j] == gen.charAt(j)) ? '0' : '1';
        }
        return new String(w, w.length - (g - 1), g - 1);
    }
 
    static boolean allZero(String s) {
        return s.chars().allMatch(ch -> ch == '0');
    }
 
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
 
        System.out.println("Choose generator polynomial:");
        for (int i = 0; i < PRESETS.length; i++)
            System.out.println("  " + (i + 1) + ") " + PRESETS[i][0] + "  = " + PRESETS[i][1]);
        System.out.println("  4) Enter my own");
        System.out.print("Choice: ");
        int c = sc.nextInt();
        String gen;
        if (c >= 1 && c <= 3) gen = PRESETS[c - 1][1];
        else {
            System.out.print("Generator bits: ");
            gen = sc.next();
        }
        System.out.print("Data bits: ");
        String data = sc.next();
        sc.nextLine();
 
        // ----- sender -----
        String padded = data + "0".repeat(gen.length() - 1);
        String crc = remainder(padded, gen);
        String frame = data + crc;
        System.out.println("\n--- SENDER ---");
        System.out.println("Data            : " + data);
        System.out.println("Generator       : " + gen);
        System.out.println("Data + zeros    : " + padded);
        System.out.println("CRC remainder   : " + crc);
        System.out.println("Frame sent      : " + frame);
 
        // ----- channel -----
        System.out.print("\nPositions to flip, 1-based, space separated (blank = clean channel): ");
        String line = sc.nextLine().trim();
        char[] rx = frame.toCharArray();
        if (!line.isEmpty()) {
            for (String p : line.split("\\s+")) {
                int pos = Integer.parseInt(p);
                if (pos >= 1 && pos <= rx.length) rx[pos - 1] = rx[pos - 1] == '0' ? '1' : '0';
            }
        }
        String received = new String(rx);
 
        // ----- receiver -----
        String check = remainder(received, gen);
        System.out.println("\n--- RECEIVER ---");
        System.out.println("Frame received  : " + received);
        System.out.println("Remainder       : " + check);
        System.out.println(allZero(check) ? "Result: frame accepted (no error detected)."
                : "Result: frame REJECTED (error detected).");
    }
}
