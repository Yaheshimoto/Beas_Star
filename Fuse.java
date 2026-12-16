import java.io.*;
import java.util.*;

/**
 * Fuse   (part 17 of 20)
 * Feature tags: [F16]
 * Where: main menu 6
 * This file extends Crater, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Fuse extends Crater {

    // ===== [F16] FUSE =====
    // lists roster + Crater beasts (except target) with continuous numbering
    static List<Beast> fuseList(Beast target, String footer) {
        List<Beast> all = new ArrayList<Beast>();
        header("F U S E");
        if (target != null) {
            row("Target: " + target.name + " Lv" + target.level);
            row("EXP   : " + target.exp + "/" + target.expToNext());
            sep();
        }
        row("-- ROSTER --");
        for (Beast b : team) {
            if (b == target) continue;
            all.add(b);
            row(all.size() + ") " + b.shortLine());
        }
        row("-- CRATER --");
        for (Beast b : sortedCrater(false)) {
            if (b == target) continue;
            all.add(b);
            row(all.size() + ") " + b.shortLine());
        }
        sep();
        row(footer);
        askInput();
        return all;
    }

    static void fuseMenu() {
        if (team.size() + crater.size() < 2) {
            System.out.println("You need at least 2 beasts to fuse.");
            return;
        }
        List<Beast> all = fuseList(null, "Pick beast to power up");
        int n = readInt();
        if (n < 1 || n > all.size()) return;
        Beast target = all.get(n - 1);

        while (true) {
            if (target.level >= MAX_LEVEL) {
                System.out.println(target.name + " is at max level!");
                return;
            }
            if (team.size() + crater.size() < 2) {
                System.out.println("No beasts left to fuse.");
                return;
            }
            List<Beast> food = fuseList(target, "Number = feed, 0 = done");
            int m = readInt();
            if (m == 0) return;
            if (m < 1 || m > food.size()) continue;

            Beast f = food.get(m - 1);
            int xp = fuseExp(f);
            System.out.print("Fuse " + f.name + " (" + f.stars + "* Lv" + f.level + ") into "
                    + target.name + " for +" + xp + " EXP? (y/n) > ");
            if (!in.nextLine().trim().equalsIgnoreCase("y")) continue;

            if (team.contains(f)) team.remove(f);
            else crater.remove(f);
            returnHeld(f);

            header("** FUSED! **");
            row(f.name + " " + f.stars + "* Lv" + f.level);
            row("-> " + target.name);
            row("+" + xp + " EXP");
            top();
            target.gainExp(xp);
        }
    }
}
