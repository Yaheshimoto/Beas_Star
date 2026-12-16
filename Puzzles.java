import java.io.*;
import java.util.*;

/**
 * The 12 constellation puzzles   (part 11 of 20)
 * Feature tags: [F23]
 * Where: played from Star Adventure
 * This file extends Ending, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Puzzles extends Ending {

    // ===== [F23] PUZZLES =====
    // every puzzle returns the number of mistakes (0 = flawless), or -1 if the
    // player gave up or failed
    static int puzzle(Constellation c, int idx) {
        String n = c.name, t = c.trial;
        switch (idx) {
            case 0:
                return askText(n, t, "A dragon that never sleeps guards me in a sacred grove. "
                        + "Heroes sailed the seas to win me. I am gold, and I am wool. What am I?",
                        "Jason and his Argonauts sought it.",
                        "fleece", "goldenfleece", "thegoldenfleece", "goldfleece");
            case 1:
                return askText(n, t, "The bull doubles its speed with every leap: 3, 6, 12, 24, ... "
                        + "What number comes next?", "Each number is doubled.", "48");
            case 2:
                return memoryPuzzle(n, t);
            case 3:
                return askText(n, t, "The crab scuttles along my shore. The Moon pulls me twice a day. "
                        + "I rise, I fall, I never rest. What am I?",
                        "Beaches feel the Moon's pull.", "tide", "tides", "thetide", "thetides");
            case 4: {
                int a = askText(n, t + " 1/2", "Unscramble the brightest star in the Lion: UGLUSER",
                        "Its name means 'little king'.", "regulus");
                if (a < 0) return -1;
                int b = askText(n, t + " 2/2", "Heracles fought the ___ Lion. Unscramble: ENAMEN",
                        "It was slain in the valley of Nemea.", "nemean");
                if (b < 0) return -1;
                return a + b;
            }
            case 5:
                return orderPuzzle(n, t, "Astraea teaches the harvest. Put the steps in the right order.",
                        new String[]{"Plow the field", "Sow the seeds", "Water the sprouts", "Reap the wheat"},
                        "You can't pick what you haven't planted.");
            case 6:
                return balancePuzzle(n, t);
            case 7:
                return matchupPuzzle(n, t);
            case 8:
                return archerPuzzle(n, t);
            case 9:
                return frostPuzzle(n, t);
            case 10:
                return jugPuzzle(n, t);
            case 11:
                return askText(n, t, "The fish whisper a code: CRGLDF. Every letter was moved 3 steps "
                        + "forward in the alphabet. What is the word?",
                        "Move each letter back 3. C becomes Z.", "zodiac");
            default:
                return 0;
        }
    }

    static void puzzleHeader(String name, String kind) {
        header(name.toUpperCase() + " TRIAL");
        row(kind);
        sep();
    }

    // typed answer; any of the answers (lowercase, letters and digits only) wins
    static int askText(String name, String kind, String question, String hint, String... answers) {
        int mistakes = 0;
        puzzleHeader(name, kind);
        say(question);
        sep();
        row("Type your answer.");
        row("h = hint, 0 = give up");
        top();
        while (true) {
            System.out.print("> ");
            String a = in.nextLine().trim();
            if (a.equals("0")) return -1;
            if (a.equalsIgnoreCase("h")) {
                tell("Hint: " + hint);
                continue;
            }
            for (String ok : answers) {
                if (norm(a).equals(ok)) return mistakes;
            }
            mistakes++;
            System.out.println("Wrong! The stars flicker...");
            if (mistakes == 3) tell("Hint: " + hint);
        }
    }

    // Gemini: the twins show a code for a moment, then you echo it back
    static int memoryPuzzle(String name, String kind) {
        int mistakes = 0;
        int[] lens = {4, 5, 6};
        int round = 0;
        while (round < lens.length) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < lens[round]; i++) sb.append(1 + rng.nextInt(9));
            String code = sb.toString();
            puzzleHeader(name, kind + " " + (round + 1) + "/" + lens.length);
            say("Castor shows a star-code. Pollux wants it echoed back. Memorize it!");
            top();
            System.out.println("      >>  " + code + "  <<");
            pause(3000);
            for (int i = 0; i < 30; i++) System.out.println();
            System.out.print("Echo it (0 = give up) > ");
            String a = in.nextLine().trim();
            if (a.equals("0")) return -1;
            if (a.equals(code)) {
                System.out.println("The twins nod as one.");
                round++;
            } else {
                mistakes++;
                System.out.println("The echo fades... it was " + code + ". A new code!");
            }
        }
        return mistakes;
    }

    // Virgo: put the steps in the right order
    static int orderPuzzle(String name, String kind, String intro, String[] steps, String hint) {
        int n = steps.length;
        List<Integer> shown = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) shown.add(i);
        boolean sorted;
        do {
            Collections.shuffle(shown, rng);
            sorted = true;
            for (int i = 0; i < n; i++) if (shown.get(i) != i) sorted = false;
        } while (sorted);
        // answer: for each step in true order, the number it is listed under
        StringBuilder ans = new StringBuilder();
        for (int s = 0; s < n; s++) ans.append(shown.indexOf(s) + 1);
        String answer = ans.toString();

        puzzleHeader(name, kind);
        say(intro);
        sep();
        for (int i = 0; i < n; i++) row((i + 1) + ") " + steps[shown.get(i)]);
        sep();
        row("Type the numbers in order,");
        row("e.g. 3142. h = hint, 0 = give up");
        top();
        int mistakes = 0;
        while (true) {
            System.out.print("> ");
            String a = in.nextLine().trim();
            if (a.equals("0")) return -1;
            if (a.equalsIgnoreCase("h")) {
                tell("Hint: " + hint);
                continue;
            }
            if (a.replaceAll("[^0-9]", "").equals(answer)) return mistakes;
            mistakes++;
            System.out.println("That order wilts the crops!");
        }
    }

    // Libra: fill the right pan so the scales balance
    static int balancePuzzle(String name, String kind) {
        int[] w = {3, 4, 6, 9, 11, 14};
        List<Integer> ids = new ArrayList<Integer>();
        for (int i = 0; i < w.length; i++) ids.add(i);
        Collections.shuffle(ids, rng);
        int k = 2 + rng.nextInt(2);
        int target = 0; // sum of a random pick, so it can always be solved
        for (int i = 0; i < k; i++) target += w[ids.get(i)];

        puzzleHeader(name, kind);
        say("The scales hold a weight. Fill the other pan to balance it exactly. Each weight can be used once.");
        sep();
        row("Left pan : " + target);
        StringBuilder sb = new StringBuilder();
        for (int x : w) sb.append(x).append(' ');
        row("Weights  : " + sb.toString().trim());
        sep();
        row("Type weights, e.g. 3 9");
        row("0 = give up");
        top();
        int mistakes = 0;
        while (true) {
            System.out.print("> ");
            String a = in.nextLine().trim();
            if (a.equals("0")) return -1;
            int sum = 0;
            boolean ok = a.length() > 0;
            List<Integer> used = new ArrayList<Integer>();
            for (String p : a.split("[^0-9]+")) {
                if (p.length() == 0) continue;
                int v;
                try { v = Integer.parseInt(p); } catch (NumberFormatException e) { ok = false; break; }
                if (!inArray(w, v) || used.contains(v)) { ok = false; break; }
                used.add(v);
                sum += v;
            }
            if (!ok || used.isEmpty()) {
                System.out.println("Use the listed weights, once each.");
                continue;
            }
            if (sum == target) return mistakes;
            mistakes++;
            System.out.println(sum < target ? "The scales tip: too light!" : "The scales tip: too heavy!");
        }
    }

    // base elements that hit e for 1.5x (no mutual matchups, so the answer is exact)
    static List<Element> baseWeak(Element e) {
        List<Element> r = new ArrayList<Element>();
        for (Element x : weakTo(e)) {
            if (!x.star && !strong.get(e).contains(x)) r.add(x);
        }
        return r;
    }

    // Scorpio: a quiz on the Element Chart, three wrong answers and the venom wins
    static int matchupPuzzle(String name, String kind) {
        List<Element> targets = new ArrayList<Element>();
        for (Element e : baseElements()) if (!baseWeak(e).isEmpty()) targets.add(e);
        Collections.shuffle(targets, rng);
        int rounds = 4, lives = 3, mistakes = 0, q = 0;

        puzzleHeader(name, kind);
        say("Answer " + rounds + " questions about the Element Chart. Three wrong answers and the venom wins.");
        top();
        while (q < rounds) {
            Element t = targets.get(q);
            List<Element> good = baseWeak(t);
            Element right = good.get(rng.nextInt(good.size()));
            List<Element> opts = new ArrayList<Element>();
            opts.add(right);
            List<Element> others = baseElements();
            Collections.shuffle(others, rng);
            for (Element e : others) {
                if (opts.size() == 3) break;
                if (e != t && !good.contains(e) && !opts.contains(e)) opts.add(e);
            }
            Collections.shuffle(opts, rng);

            System.out.println();
            top();
            row("Q" + (q + 1) + "/" + rounds + "   Lives: " + lives);
            sep();
            row("Which element deals");
            row("1.5x damage to " + t + "?");
            sep();
            for (int i = 0; i < opts.size(); i++) row((i + 1) + ") " + opts.get(i));
            sep();
            row("0 = give up");
            askInput();
            int pick = readInt();
            if (pick == 0) return -1;
            if (pick >= 1 && pick <= opts.size() && opts.get(pick - 1) == right) {
                System.out.println("Correct!");
                q++;
            } else {
                lives--;
                mistakes++;
                System.out.println("Wrong! The venom spreads...");
                if (lives == 0) {
                    System.out.println("The venom wins! Study the Element Chart and return.");
                    return -1;
                }
            }
        }
        return mistakes;
    }

    // Sagittarius: find the hidden star with 6 arrows (higher / lower)
    static int archerPuzzle(String name, String kind) {
        int mistakes = 0;
        while (true) {
            int star = 1 + rng.nextInt(50);
            int arrows = 6;
            puzzleHeader(name, kind);
            say("A star hides on the number line, 1 to 50. Loose an arrow at a number and the Archer says higher or lower. You have 6 arrows.");
            top();
            while (arrows > 0) {
                System.out.print("Arrows " + arrows + " (0 = give up) > ");
                int g = readInt();
                if (g == 0) return -1;
                if (g < 1 || g > 50) {
                    System.out.println("Aim between 1 and 50.");
                    continue;
                }
                arrows--;
                if (g == star) {
                    System.out.println("Bullseye! The star shatters into light.");
                    return mistakes;
                }
                System.out.println(g < star ? "Too low! Aim higher." : "Too high! Aim lower.");
            }
            mistakes++;
            System.out.println("Out of arrows! The star was " + star + ". It hides again...");
        }
    }

    // Capricorn: 3x3 lights-out. Pressing a tile flips it and its neighbours.
    static void press(boolean[] g, int i) {
        int r = i / 3, c = i % 3;
        g[i] = !g[i];
        if (r > 0) g[i - 3] = !g[i - 3];
        if (r < 2) g[i + 3] = !g[i + 3];
        if (c > 0) g[i - 1] = !g[i - 1];
        if (c < 2) g[i + 1] = !g[i + 1];
    }

    static boolean allThawed(boolean[] g) {
        for (boolean b : g) if (b) return false;
        return true;
    }

    static int frostPuzzle(String name, String kind) {
        boolean[] g = new boolean[9]; // true = frozen
        List<Integer> ids = new ArrayList<Integer>();
        for (int i = 0; i < 9; i++) ids.add(i);
        Collections.shuffle(ids, rng);
        int par = 3 + rng.nextInt(2); // pressing 3-4 different tiles always leaves a solvable board
        for (int i = 0; i < par; i++) press(g, ids.get(i));
        int moves = 0;

        puzzleHeader(name, kind);
        say("Ice covers the peak. Pressing a tile flips it and the tiles next to it (up, down, left, right). Thaw every tile.");
        while (true) {
            System.out.println();
            top();
            row("O = frozen    . = thawed");
            sep();
            for (int r = 0; r < 3; r++) {
                String line = "";
                for (int c = 0; c < 3; c++) line += g[r * 3 + c] ? "O " : ". ";
                row("   " + line + "      " + (r * 3 + 1) + " " + (r * 3 + 2) + " " + (r * 3 + 3));
            }
            sep();
            row("Moves: " + moves + "   0 = give up");
            top();
            System.out.print("Press tile 1-9 > ");
            int n = readInt();
            if (n == 0) return -1;
            if (n < 1 || n > 9) continue;
            press(g, n - 1);
            moves++;
            if (allThawed(g)) {
                System.out.println("The peak thaws. Spring returns!");
                return Math.max(0, moves - par);
            }
        }
    }

    // Aquarius: measure exactly 4 liters with a 3 and a 5 liter jar
    static int jugPuzzle(String name, String kind) {
        int a = 0, b = 0, moves = 0;
        puzzleHeader(name, kind);
        say("The Water-Bearer has two jars: 3 liters and 5 liters, no markings. Get exactly 4 liters in the big jar.");
        while (true) {
            System.out.println();
            top();
            row("Small jar (3): " + a + " " + bar(a, 3, 6));
            row("Big jar   (5): " + b + " " + bar(b, 5, 6));
            sep();
            row("1) Fill small  2) Fill big");
            row("3) Empty small 4) Empty big");
            row("5) Pour small > big");
            row("6) Pour big > small");
            row("0) Give up");
            askInput();
            int n = readInt();
            if (n == 0) return -1;
            if (n == 1) a = 3;
            else if (n == 2) b = 5;
            else if (n == 3) a = 0;
            else if (n == 4) b = 0;
            else if (n == 5) { int t = Math.min(a, 5 - b); a -= t; b += t; }
            else if (n == 6) { int t = Math.min(b, 3 - a); b -= t; a += t; }
            else continue;
            moves++;
            if (b == 4) {
                System.out.println("Exactly 4 liters. The jar glows!");
                return Math.max(0, moves - 8);
            }
        }
    }
}
