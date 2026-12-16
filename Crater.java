import java.io.*;
import java.util.*;

/**
 * Crater (storage)   (part 16 of 20)
 * Feature tags: [F15]
 * Where: main menu 5
 * This file extends StatusGuide, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Crater extends StatusGuide {

    // ===== [F15] CRATER (storage) =====
    // strongest first: stars, then level, then overall power
    static Comparator<Beast> strongestFirst = new Comparator<Beast>() {
        public int compare(Beast a, Beast b) {
            if (a.stars != b.stars) return b.stars - a.stars;
            if (a.level != b.level) return b.level - a.level;
            return b.power() - a.power();
        }
    };

    // grouped by element, strongest first inside each group
    static Comparator<Beast> byElement = new Comparator<Beast>() {
        public int compare(Beast a, Beast b) {
            if (a.el != b.el) return a.el.ordinal() - b.el.ordinal();
            return strongestFirst.compare(a, b);
        }
    };

    // EXP a beast gives when it is fused into another
    static int fuseExp(Beast b) {
        return b.stars * 15 + b.level * 5;
    }

    static List<Beast> sortedCrater(boolean elementView) {
        List<Beast> v = new ArrayList<Beast>(crater);
        Collections.sort(v, elementView ? byElement : strongestFirst);
        return v;
    }

    // new beasts go to the roster; if it is full they go to the Crater
    static void receive(Beast b) {
        if (team.size() < TEAM_LIMIT) {
            team.add(b);
            return;
        }
        crater.add(b);
        System.out.println("Roster full! " + b.name + " was sent to the Crater.");
        enforceCraterLimit();
    }

    // over the limit: weakest beasts are fused as EXP into the strongest one
    static void enforceCraterLimit() {
        while (crater.size() > CRATER_LIMIT) {
            List<Beast> v = sortedCrater(false);
            Beast strongest = v.get(0);
            Beast weakest = v.get(v.size() - 1);
            crater.remove(weakest);
            int xp = fuseExp(weakest);
            header("CRATER FUSION");
            row(weakest.name + " " + weakest.stars + "* Lv" + weakest.level);
            row("fused into " + strongest.name);
            if (strongest.level >= MAX_LEVEL) {
                row("Max level, EXP lost");
            } else {
                row("+" + xp + " EXP");
            }
            top();
            returnHeld(weakest);
            strongest.gainExp(xp);
        }
    }

    static void craterMenu() {
        while (true) {
            header("C R A T E R");
            row("Stored: " + crater.size() + "/" + CRATER_LIMIT);
            row("Roster: " + team.size() + "/" + TEAM_LIMIT);
            sep();
            row("1) Sort: Strongest first");
            row("2) Sort: By element");
            row("3) Move to roster");
            row("4) Store from roster");
            row("0) Back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n == 1) craterView(false);
            else if (n == 2) craterView(true);
            else if (n == 3) craterWithdraw();
            else if (n == 4) craterStore();
        }
    }

    static void craterList(List<Beast> v, boolean elementView, String footer) {
        header(elementView ? "CRATER: ELEMENT" : "CRATER: STRONGEST");
        if (v.isEmpty()) row("(empty)");
        Element last = null;
        for (int i = 0; i < v.size(); i++) {
            Beast b = v.get(i);
            if (elementView && b.el != last) {
                row("-- " + b.el + " --");
                last = b.el;
            }
            row((i + 1) + ") " + b.shortLine());
        }
        sep();
        row(footer);
        askInput();
    }

    static void craterView(boolean elementView) {
        while (true) {
            List<Beast> v = sortedCrater(elementView);
            craterList(v, elementView, "Number = stats, 0 = back");
            int n = readInt();
            if (n == 0) return;
            if (n >= 1 && n <= v.size()) statsPanel(v.get(n - 1));
        }
    }

    static void craterWithdraw() {
        if (crater.isEmpty()) {
            System.out.println("The Crater is empty.");
            return;
        }
        if (team.size() >= TEAM_LIMIT) {
            System.out.println("Roster is full! (" + TEAM_LIMIT + ")");
            return;
        }
        List<Beast> v = sortedCrater(false);
        craterList(v, false, "Number = move, 0 = back");
        int n = readInt();
        if (n >= 1 && n <= v.size()) {
            Beast b = v.get(n - 1);
            crater.remove(b);
            team.add(b);
            System.out.println(b.name + " joined your roster.");
        }
    }

    static void craterStore() {
        if (team.isEmpty()) {
            System.out.println("No beasts in your roster.");
            return;
        }
        if (crater.size() >= CRATER_LIMIT) {
            System.out.println("The Crater is full! (" + CRATER_LIMIT + ")");
            return;
        }
        header("STORE A BEAST");
        for (int i = 0; i < team.size(); i++) {
            row((i + 1) + ") " + team.get(i).shortLine());
        }
        sep();
        row("Number = store, 0 = back");
        askInput();
        int n = readInt();
        if (n >= 1 && n <= team.size()) {
            Beast b = team.remove(n - 1);
            crater.add(b);
            System.out.println(b.name + " was stored in the Crater.");
        }
    }
}
