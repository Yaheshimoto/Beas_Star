import java.io.*;
import java.util.*;

/**
 * Game data   (part 6 of 20)
 * Feature tags: [F10]
 * Where: beast lists, wish costs, limits, constellation data
 * This file extends Beasts, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class GameData extends Beasts {

    // ===== [F10] GAME DATA =====
    static List<Beast> pool = new ArrayList<Beast>();
    static List<Beast> team = new ArrayList<Beast>();
    static int fragments = 100;
    static List<Beast> rarePool = new ArrayList<Beast>(); // 3 to 6 star beasts (Wish only)
    static List<Beast> crater = new ArrayList<Beast>();   // storage when the roster is full
    static final int TEAM_LIMIT = 6;
    static final int CRATER_LIMIT = 50;
    static final int WISH_COST_3 = 100;
    static final int WISH_COST_4 = 250;
    static final int WISH_COST_5 = 500;
    static final int WISH_COST_6 = 1000;

    // every beast that can be fought or wished for
    static void initBeasts() {
        // name, element, stars, hp, physAtk, physDef, magAtk, magDef
        pool.add(new Beast("Aquaru", Element.WATER, 1, 50, 8, 6, 12, 8));
        pool.add(new Beast("Embit", Element.FIRE, 1, 45, 7, 5, 13, 6));
        pool.add(new Beast("Sprig", Element.LEAF, 1, 52, 9, 7, 9, 9));
        pool.add(new Beast("Pebblo", Element.EARTH, 2, 70, 12, 14, 6, 8));
        pool.add(new Beast("Dustclaw", Element.GROUND, 2, 62, 14, 10, 5, 7));
        pool.add(new Beast("Fangor", Element.BEAST, 2, 80, 16, 8, 3, 5));

        // ----- WISH BEASTS (not found in battle) -----
        // 3 star
        rarePool.add(new Beast("Tidalon", Element.WATER, 3, 90, 15, 12, 21, 14));
        rarePool.add(new Beast("Cinderhorn", Element.FIRE, 3, 84, 14, 10, 23, 12));
        rarePool.add(new Beast("Mossback", Element.LEAF, 3, 96, 18, 15, 16, 16));
        // 4 star
        rarePool.add(new Beast("Quakeron", Element.GROUND, 4, 110, 25, 17, 10, 12));
        rarePool.add(new Beast("Bastion", Element.EARTH, 4, 125, 22, 26, 12, 16));
        rarePool.add(new Beast("Direfang", Element.BEAST, 4, 115, 28, 15, 8, 10));
        // 5 star
        rarePool.add(new Beast("Leviathor", Element.WATER, 5, 140, 22, 20, 36, 24));
        rarePool.add(new Beast("Infernyx", Element.FIRE, 5, 130, 20, 16, 38, 20));
        rarePool.add(new Beast("Titanor", Element.BEAST, 5, 150, 38, 22, 12, 18));

        // ----- MULTI-ELEMENT BEASTS (stats come from their elements) -----
        // 3 star
        rarePool.add(make("Emberfox", 3, Element.FIRE));
        rarePool.add(make("Steamwisp", 3, Element.WATER, Element.FIRE));
        rarePool.add(make("Thornpaw", 3, Element.LEAF, Element.BEAST));
        rarePool.add(make("Mudsnout", 3, Element.GROUND, Element.WATER));
        // 4 star
        rarePool.add(make("Magmaroc", 4, Element.FIRE, Element.EARTH));
        rarePool.add(make("Gladewyrm", 4, Element.LEAF, Element.WATER));
        rarePool.add(make("Stonemaw", 4, Element.EARTH, Element.BEAST));
        rarePool.add(make("Primeval", 4, Element.LEAF, Element.BEAST, Element.EARTH));
        // 5 star
        rarePool.add(make("Volcanor", 5, Element.FIRE, Element.GROUND, Element.EARTH));
        rarePool.add(make("Abysswyrm", 5, Element.WATER, Element.BEAST));
        rarePool.add(make("Worldtree", 5, Element.LEAF, Element.EARTH, Element.WATER));
        rarePool.add(make("Chimera", 5, Element.FIRE, Element.BEAST, Element.LEAF));

        // ----- 6 STAR: broke through the max star rank -----
        // Artami: one beast, two aspects. It attacks as its LIGHT aspect, then as its
        // DARK aspect, and swaps after every attack. HP is shared; the other stats
        // follow the element. After each attack the OTHER aspect backs it up with a
        // follow-up strike (see supportStrike).
        int[] lt = statsFor(6, Element.LIGHT);
        int[] dk = statsFor(6, Element.DARK);
        Beast artami = new Beast("Artami", Element.LIGHT, 6, lt[0], lt[1], lt[2], lt[3], lt[4]);
        artami.formName = new String[]{"Artami", "Artami"};
        artami.formEl = new Element[]{Element.LIGHT, Element.DARK};
        artami.formStat = new int[][]{
            {lt[1], lt[2], lt[3], lt[4]},
            {dk[1], dk[2], dk[3], dk[4]}
        };
        rarePool.add(artami);
    }

    // ----- adventure data (used by the shop, battle, puzzles and adventure menus) -----
    static final int LEGEND_HP = 125;      // legendary beasts have +25% HP
    static final int ENRAGE_PCT = 125;     // attack % once a legend drops to 50% HP
    static final int FLAWLESS_BONUS = 50;  // fragments for a mistake-free puzzle
    static final int BADGE_BASE = 100;     // fragments for a first Star Badge ...
    static final int BADGE_STEP = 40;      // ... plus this much per constellation
    static final int STAR_MULT = 2;        // a rematch pays this many times the wild reward ...
    static final int REMATCH_STEP = 15;    // ... plus this much per constellation
    static final int REMATCH_DROP = 40;    // % chance of a consumable drop on a rematch
    static final int REMATCH_HOLD_DROP = 10; // % chance of a hold item drop on a rematch
    static final int SHOP_CHANCE = 65;     // % a wandering shop appears on the road to a constellation
    static final int SHOP_CONSUMABLES = 3; // random stock per visit
    static final int SHOP_HOLDS = 2;
    static final int ZODIAC_BONUS = 1000;  // fragments for collecting all 12 badges

    static class Constellation {
        String name, beast, title, trial, lore;
        Element el;
        int stars, level;
        String[] map;
        boolean badge = false;   // Star Badge earned
        boolean solved = false;  // puzzle solved (the seal stays broken)
        int mistakes = 0;        // mistakes made in the puzzle

        Constellation(String name, String beast, String title, String trial,
                      Element el, int stars, int level, String lore, String... map) {
            this.name = name; this.beast = beast; this.title = title; this.trial = trial;
            this.el = el; this.stars = stars; this.level = level;
            this.lore = lore; this.map = map;
        }
    }

    static List<Constellation> zodiac = new ArrayList<Constellation>();
    static boolean zodiacPaid = false;

    // ----- element lookups (used by the guides, stats panel and puzzles) -----
    // ===== [F13] BEAST GUIDE =====
    static String elementList(List<Element> l) {
        return elementList(l, 99);
    }

    // full names if they fit in max characters, otherwise 2-letter codes
    static String elementList(List<Element> l, int max) {
        if (l.isEmpty()) return "-";
        StringBuilder sb = new StringBuilder();
        for (Element e : l) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e);
        }
        if (sb.length() <= max) return sb.toString();
        sb = new StringBuilder();
        for (Element e : l) {
            if (sb.length() > 0) sb.append(',');
            sb.append(e.code);
        }
        return sb.toString();
    }

    // elements this beast hits for extra damage (all its elements combined)
    static List<Element> strongOf(List<Element> els) {
        List<Element> r = new ArrayList<Element>();
        for (Element e : els) {
            for (Element x : strong.get(e)) {
                if (!r.contains(x)) r.add(x);
            }
        }
        return r;
    }

    // elements that hit this beast for extra damage
    static List<Element> weakOf(List<Element> els) {
        List<Element> r = new ArrayList<Element>();
        for (Element e : els) {
            for (Element x : weakTo(e)) {
                if (!r.contains(x)) r.add(x);
            }
        }
        return r;
    }

    // status effect(s) a beast can cause: full name for one, codes for several
    static String effectText(Beast b) {
        List<Status> list = new ArrayList<Status>();
        for (Element e : b.els) {
            Status st = fxOf.get(e);
            if (st != null && !list.contains(st)) list.add(st);
        }
        if (list.isEmpty()) return "-";
        if (list.size() == 1) {
            Status st = list.get(0);
            return st.label + (st == Status.STURDY ? " (self) " : " ") + FX_CHANCE + "%";
        }
        StringBuilder sb = new StringBuilder();
        for (Status st : list) {
            if (sb.length() > 0) sb.append('/');
            sb.append(st.code);
        }
        return sb.toString() + " " + FX_CHANCE + "%";
    }

    // elements that hit this element for extra damage
    static List<Element> weakTo(Element el) {
        List<Element> r = new ArrayList<Element>();
        for (Element x : Element.values()) {
            if (strong.get(x).contains(el)) r.add(x);
        }
        return r;
    }

    static List<Element> baseElements() {
        List<Element> r = new ArrayList<Element>();
        for (Element e : Element.values()) if (!e.star) r.add(e);
        return r;
    }
}
