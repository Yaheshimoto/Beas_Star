import java.io.*;
import java.util.*;

/**
 * Autosave and load   (part 19 of 20)
 * Feature tags: [F12]
 * Where: beaststar.sav
 * This file extends Wish, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Autosave extends Wish {

    // ===== [F12] AUTOSAVE (beaststar.sav, delete it to start over) =====
    static final File SAVE = new File("beaststar.sav");

    static String beastLine(String tag, Beast b) {
        b.resetForm(); // two-form beasts are saved in their first form
        return tag + "|" + b.name + "|" + b.stars + "|" + elementList(b.els) + "|" + b.level + "|" + b.exp
            + "|" + b.bHp + "|" + b.bPa + "|" + b.bPd + "|" + b.bMa + "|" + b.bMd + "|" + b.held;
    }

    static Beast parseBeast(String[] p) {
        String[] n = p[3].split(", ");
        Element[] els = new Element[n.length];
        for (int i = 0; i < n.length; i++) els[i] = Element.valueOf(n[i]);
        int[] s = new int[5];
        for (int i = 0; i < 5; i++) s[i] = Integer.parseInt(p[6 + i]);
        Beast b = new Beast(p[1], els, Integer.parseInt(p[2]), s[0], s[1], s[2], s[3], s[4]);
        b.level = Integer.parseInt(p[4]);
        b.exp = Integer.parseInt(p[5]);
        b.held = p[11].equals("null") ? null : Item.valueOf(p[11]);
        for (Beast r : rarePool) { // two-form beasts get their forms back
            if (r.hasForms() && r.name.equals(p[1])) { b.formName = r.formName; b.formEl = r.formEl; b.formStat = r.formStat; }
        }
        b.recalc();
        b.hp = b.maxHp;
        return b;
    }

    static void saveGame() {
        try {
            File tmp = new File("beaststar.tmp");
            PrintWriter w = new PrintWriter(tmp);
            w.println("F|" + fragments + "|" + zodiacPaid + "|" + ascension);
            for (Item it : Item.values()) if (count(it) > 0) w.println("I|" + it + "|" + count(it));
            for (Constellation c : zodiac) w.println("Z|" + c.name + "|" + c.badge + "|" + c.solved + "|" + c.mistakes);
            for (Beast b : team) w.println(beastLine("T", b));
            for (Beast b : crater) w.println(beastLine("C", b));
            w.close();
            SAVE.delete();
            tmp.renameTo(SAVE);
        } catch (IOException e) { }
    }

    // returns true if a save was found and loaded
    static boolean loadGame() {
        if (!SAVE.exists()) return false;
        try {
            BufferedReader r = new BufferedReader(new FileReader(SAVE));
            List<Beast> t = new ArrayList<Beast>(), c = new ArrayList<Beast>();
            List<String[]> z = new ArrayList<String[]>();
            Map<Item, Integer> bg = new EnumMap<Item, Integer>(Item.class);
            int fr = -1, asc = 0;
            boolean paid = false;
            for (String l; (l = r.readLine()) != null; ) {
                String[] p = l.split("\\|");
                if (p[0].equals("F")) { fr = Integer.parseInt(p[1]); paid = Boolean.parseBoolean(p[2]); if (p.length > 3) asc = Integer.parseInt(p[3]); }
                else if (p[0].equals("I")) bg.put(Item.valueOf(p[1]), Integer.parseInt(p[2]));
                else if (p[0].equals("Z")) z.add(p);
                else if (p[0].equals("T")) t.add(parseBeast(p));
                else if (p[0].equals("C")) c.add(parseBeast(p));
            }
            r.close();
            if (fr < 0) throw new IOException("not a save file");
            fragments = fr; zodiacPaid = paid; ascension = asc;
            bag.putAll(bg); team.addAll(t); crater.addAll(c);
            for (String[] p : z) {
                for (Constellation k : zodiac) {
                    if (k.name.equals(p[1])) { k.badge = p[2].equals("true"); k.solved = p[3].equals("true"); k.mistakes = Integer.parseInt(p[4]); }
                }
            }
            return true;
        } catch (Exception e) {
            SAVE.renameTo(new File("beaststar.bad")); // keep the broken file, start fresh
            System.out.println("Save unreadable (kept as beaststar.bad). New game.");
            return false;
        }
    }
}
