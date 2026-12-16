import java.io.*;
import java.util.*;

/**
 * Star Badges   (part 13 of 20)
 * Feature tags: [F21]
 * Where: main menu 9
 * This file extends Adventure, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Badges extends Adventure {

    // ===== [F21] STAR BADGES =====
    static void badgeMenu() {
        while (true) {
            header("STAR BADGES");
            row("Collected: " + badgeCount() + "/" + zodiac.size());
            row(bar(badgeCount(), zodiac.size(), 20));
            sep();
            for (int i = 0; i < zodiac.size(); i++) {
                Constellation c = zodiac.get(i);
                row((i + 1) + ") " + (c.badge ? "[*] " : "[ ] ") + c.name);
            }
            sep();
            row("Number = view, 0 = back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n >= 1 && n <= zodiac.size()) badgeDetail(zodiac.get(n - 1));
        }
    }

    static void badgeDetail(Constellation c) {
        System.out.println();
        top();
        if (!c.badge) {
            title(c.name.toUpperCase());
            sep();
            row("Badge not earned yet.");
            row("Solve the puzzle and");
            row("defeat the guardian.");
            top();
            return;
        }
        title("* " + c.name.toUpperCase() + " BADGE *");
        sep();
        printMap(c);
        sep();
        row("Guardian: " + c.beast);
        row("Element : " + c.el);
        if (passiveName(c.el) != null) {
            row("Power   : " + passiveName(c.el));
            for (String d : passiveDesc(c.el)) row("  " + d);
        } else if (fxOf.get(c.el) != null) {
            row("Effect  : " + fxOf.get(c.el).label + " " + FX_CHANCE + "%");
        }
        top();
    }
}
