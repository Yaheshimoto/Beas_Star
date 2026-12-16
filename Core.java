import java.io.*;
import java.util.*;

/**
 * UI and text helpers   (part 1 of 20)
 * Feature tags: [F00]
 * Where: panels, text wrapping, input, random numbers
 * This file extends nothing (it is the base), so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Core {

    // shared by every menu: random numbers and keyboard input
    static Random rng = new Random();
    static Scanner in = new Scanner(System.in);

    // ===== [F00] UI & TEXT HELPERS (panels, text wrapping, input) =====
    static final int W = 32; // inner width, fits a phone screen

    static String rep(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
    static void top()  { System.out.println("+" + rep('=', W) + "+"); }
    static void sep()  { System.out.println("+" + rep('-', W) + "+"); }
    static void row(String s) {
        if (s.length() > W - 2) s = s.substring(0, W - 2);
        System.out.println("| " + s + rep(' ', W - 2 - s.length()) + " |");
    }
    static void title(String s) {
        int pad = (W - s.length()) / 2;
        String line = rep(' ', pad) + s;
        System.out.println("|" + line + rep(' ', W - line.length()) + "|");
    }
    static String bar(int cur, int max, int len) {
        int filled = max > 0 ? cur * len / max : 0;
        if (cur > 0 && filled == 0) filled = 1;
        if (filled > len) filled = len;
        String fill = filled > 0 && filled < len ? rep('=', filled - 1) + ">" : rep('=', filled);
        return "[" + fill + rep('.', len - filled) + "]";
    }
    // HP bar: fills with ! when HP is under 25%
    static String hpBar(int cur, int max, int len) {
        if (cur <= 0 || cur * 4 >= max) return bar(cur, max, len);
        return "[" + rep('!', Math.max(1, cur * len / max)) + rep('.', len - Math.max(1, cur * len / max)) + "]";
    }
    static String pad(String s, int n) {
        while (s.length() < n) s += " ";
        return s;
    }

    // blank line, top border, centered title, divider: the start of most panels
    static void header(String text) {
        System.out.println();
        top();
        title(text);
        sep();
    }

    // bottom border plus the "> " input prompt
    static void askInput() {
        top();
        System.out.print("> ");
    }

    static List<String> wrap(String text, int max) {
        List<String> out = new ArrayList<String>();
        String line = "";
        for (String w : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + w.length() > max) {
                out.add(line);
                line = w;
            } else {
                line = line.length() == 0 ? w : line + " " + w;
            }
        }
        if (line.length() > 0) out.add(line);
        return out;
    }

    // wrapped text inside a panel
    static void say(String text) {
        for (String l : wrap(text, W - 2)) row(l);
    }

    // wrapped text outside a panel
    static void tell(String text) {
        for (String l : wrap(text, W)) System.out.println(l);
    }

    static String norm(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    static void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }

    static boolean inArray(int[] arr, int v) {
        for (int x : arr) if (x == v) return true;
        return false;
    }

    static int readInt() {
        try {
            return Integer.parseInt(in.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }

    static void more() {
        System.out.print("  (press Enter) ");
        in.nextLine();
    }
}
