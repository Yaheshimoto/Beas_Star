import java.io.*;
import java.util.*;

/**
 * Wish (gacha)   (part 18 of 20)
 * Feature tags: [F17]
 * Where: main menu 2
 * This file extends Fuse, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Wish extends Fuse {

    // ===== [F17] WISH =====
    static void wishMenu() {
        while (true) {
            header("W I S H");
            row("Fragments: " + fragments);
            sep();
            row("1) 3 Star Wish (" + WISH_COST_3 + ")");
            row("2) 4 Star Wish (" + WISH_COST_4 + ")");
            row("3) 5 Star Wish (" + WISH_COST_5 + ")");
            row("4) 6 Star Wish (" + WISH_COST_6 + ")");
            row("0) Back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n == 1) wish(3, WISH_COST_3);
            else if (n == 2) wish(4, WISH_COST_4);
            else if (n == 3) wish(5, WISH_COST_5);
            else if (n == 4) wish(6, WISH_COST_6);
        }
    }

    static void wish(int stars, int cost) {
        if (fragments < cost) {
            System.out.println("Not enough fragments!");
            return;
        }
        List<Beast> options = new ArrayList<Beast>();
        for (Beast b : rarePool) {
            if (b.stars == stars) options.add(b);
        }
        if (options.isEmpty()) {
            System.out.println("No " + stars + " star beasts yet!");
            return;
        }
        fragments -= cost;
        Beast b = options.get(rng.nextInt(options.size())).copyAt(1);
        header("[ " + stars + " STAR WISH ]");
        row("You got " + b.name + "!");
        row(b.starText() + "  " + b.elFull());
        if (b.hasForms()) row("Dual form: " + b.elAllText().replace("/", " <> "));
        top();
        receive(b);
    }

    static void openBox() {
        Beast b = pool.get(rng.nextInt(pool.size())).copyAt(1);
        header("[ CLASSIC BOX ]");
        row("You got " + b.name + "!");
        row(b.starText() + "  " + b.elFull());
        top();
        receive(b);
    }
}
