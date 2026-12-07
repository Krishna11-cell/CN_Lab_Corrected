import java.util.Scanner;
 
/**
 * Experiment 3 - Single-error correcting Hamming code (even parity).
 * Positions are 1-based; positions 1,2,4,8,... hold parity bits.
 */
public class HammingCode {
 
    static int parityCount(int m) {
        int r = 0;
        while ((1 << r) < m + r + 1) r++;
        return r;
    }
 
    static boolean isPowerOfTwo(int x) {
        return (x & (x - 1)) == 0;
    }
 
    /** Builds the codeword; index 0 is unused so that array index == bit position. */
    static int[] encode(String data) {
        int m = data.length();
        int n = m + parityCount(m);
        int[] code = new int[n + 1];
 
        int d = 0;
        for (int pos = 1; pos <= n; pos++)
            if (!isPowerOfTwo(pos)) code[pos] = data.charAt(d++) - '0';
 
        for (int p = 1; p <= n; p <<= 1) {
            int ones = 0;
            for (int pos = 1; pos <= n; pos++)
                if ((pos & p) != 0 && pos != p) ones += code[pos];
            code[p] = ones % 2;                       // even parity
        }
        return code;
    }
 
    static String show(int[] code) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < code.length; i++) sb.append(code[i]);
        return sb.toString();
    }
 
    static void printLayout(int[] code) {
        StringBuilder pos = new StringBuilder("Position : ");
        StringBuilder role = new StringBuilder("Role     : ");
        StringBuilder val = new StringBuilder("Value    : ");
        int d = 1;
        for (int i = 1; i < code.length; i++) {
            pos.append(String.format("%-4d", i));
            role.append(String.format("%-4s", isPowerOfTwo(i) ? "P" + i : "D" + d++));
            val.append(String.format("%-4d", code[i]));
        }
        System.out.println(pos);
        System.out.println(role);
        System.out.println(val);
    }
 
    /** Returns the syndrome (0 means "no error"). */
    static int syndrome(int[] code) {
        int s = 0;
        for (int p = 1; p < code.length; p <<= 1) {
            int ones = 0;
            for (int pos = 1; pos < code.length; pos++)
                if ((pos & p) != 0) ones += code[pos];
            int bad = ones % 2;
            System.out.println("  check P" + p + " -> " + (bad == 0 ? "OK" : "FAIL"));
            if (bad == 1) s += p;
        }
        return s;
    }
 
    static String extract(int[] code) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < code.length; i++)
            if (!isPowerOfTwo(i)) sb.append(code[i]);
        return sb.toString();
    }
 
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Input type: 1) ASCII character   2) Raw bit string");
        System.out.print("Choice: ");
        int type = sc.nextInt();
        sc.nextLine();
 
        String data;
        if (type == 1) {
            System.out.print("Enter one character: ");
            char c = sc.nextLine().charAt(0);
            data = String.format("%7s", Integer.toBinaryString(c)).replace(' ', '0');
            System.out.println("'" + c + "' as 7-bit ASCII = " + data);
        } else {
            System.out.print("Enter data bits: ");
            data = sc.nextLine().trim();
        }
 
        int[] code = encode(data);
        System.out.println("\n--- SENDER ---");
        System.out.println("Parity bits used : " + parityCount(data.length()));
        printLayout(code);
        System.out.println("Transmitted word : " + show(code));
 
        System.out.print("\nBit position to corrupt (0 = none): ");
        int err = sc.nextInt();
        if (err >= 1 && err < code.length) {
            code[err] ^= 1;
            System.out.println("Word after channel noise : " + show(code));
        }
 
        System.out.println("\n--- RECEIVER ---");
        int syn = syndrome(code);
        if (syn == 0) {
            System.out.println("Syndrome = 0 -> no error detected.");
        } else if (syn < code.length) {
            System.out.println("Syndrome = " + syn + " -> bit " + syn + " is wrong, flipping it back.");
            code[syn] ^= 1;
            System.out.println("Corrected word : " + show(code));
        } else {
            System.out.println("Syndrome points outside the word -> more than one bit damaged.");
        }
        String recovered = extract(code);
        System.out.println("Recovered data : " + recovered);
        if (type == 1)
            System.out.println("Recovered char : " + (char) Integer.parseInt(recovered, 2));
        System.out.println(recovered.equals(data) ? "Result: data recovered correctly." : "Result: data NOT recovered.");
    }
}
