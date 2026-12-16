import java.io.*;
import java.util.*;

/**
 * Elements and the type chart   (part 2 of 20)
 * Feature tags: [F01]
 * Where: which element beats which
 * This file extends Core, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Elements extends Core {

    // ===== [F01] ELEMENTS =====
    enum Element {
        WATER("WA"), FIRE("FI"), LEAF("LE"), GROUND("GR"),
        BEAST("BE"), EARTH("EA"), LIGHT("LI"), DARK("DA"),
        // ----- STAR ELEMENTS: one for each zodiac constellation beast -----
        METAL("ME", true),   // Aries
        THUNDER("TH", true), // Taurus
        WIND("WI", true),    // Gemini
        LUNAR("LU", true),   // Cancer
        SOLAR("SO", true),   // Leo
        SPIRIT("SP", true),  // Virgo
        GRAVITY("GV", true), // Libra
        VENOM("VE", true),   // Scorpio
        COMET("CO", true),   // Sagittarius
        FROST("FR", true),   // Capricorn
        NEBULA("NE", true),  // Aquarius
        DREAM("DR", true);   // Pisces

        String code;   // 2-letter code for small panels
        boolean star;  // true for the constellation elements
        Element(String c) { this(c, false); }
        Element(String c, boolean s) { code = c; star = s; }
    }

    static Map<Element, List<Element>> strong = new HashMap<Element, List<Element>>();
    static {
        strong.put(Element.WATER, Arrays.asList(Element.FIRE, Element.GROUND));
        strong.put(Element.FIRE, Arrays.asList(Element.LEAF));
        strong.put(Element.EARTH, Arrays.asList(Element.WATER));
        strong.put(Element.GROUND, Arrays.asList(Element.FIRE));
        strong.put(Element.LEAF, Arrays.asList(Element.WATER, Element.GROUND));
        strong.put(Element.BEAST, new ArrayList<Element>());
        strong.put(Element.LIGHT, Arrays.asList(Element.DARK, Element.BEAST, Element.GROUND));
        strong.put(Element.DARK, Arrays.asList(Element.LIGHT, Element.WATER, Element.LEAF));
    }

    // adds extra matchups to an element
    static void beats(Element a, Element... targets) {
        List<Element> l = new ArrayList<Element>(strong.get(a));
        for (Element t : targets) {
            if (!l.contains(t)) l.add(t);
        }
        strong.put(a, l);
    }

    // STAR ELEMENT MATCHUPS
    // every star element beats 2 other star elements + 1 base element,
    // and is beaten by 2 star elements + 1 base element
    static {
        for (Element e : Element.values()) {
            if (!strong.containsKey(e)) strong.put(e, new ArrayList<Element>());
        }
        // star vs star (and star vs base)
        beats(Element.METAL,   Element.FROST, Element.DREAM, Element.LEAF);
        beats(Element.THUNDER, Element.METAL, Element.NEBULA, Element.WATER);
        beats(Element.WIND,    Element.THUNDER, Element.VENOM, Element.GROUND);
        beats(Element.LUNAR,   Element.SOLAR, Element.SPIRIT, Element.DARK);
        beats(Element.SOLAR,   Element.FROST, Element.DREAM, Element.EARTH);
        beats(Element.SPIRIT,  Element.GRAVITY, Element.VENOM, Element.BEAST);
        beats(Element.GRAVITY, Element.WIND, Element.COMET, Element.LIGHT);
        beats(Element.VENOM,   Element.METAL, Element.NEBULA, Element.WATER);
        beats(Element.COMET,   Element.LUNAR, Element.THUNDER, Element.GROUND);
        beats(Element.FROST,   Element.WIND, Element.COMET, Element.LEAF);
        beats(Element.NEBULA,  Element.SOLAR, Element.LUNAR, Element.FIRE);
        beats(Element.DREAM,   Element.GRAVITY, Element.SPIRIT, Element.BEAST);
        // base elements that can beat a star element
        beats(Element.FIRE,   Element.METAL, Element.FROST);
        beats(Element.EARTH,  Element.THUNDER, Element.WIND);
        beats(Element.GROUND, Element.GRAVITY);
        beats(Element.WATER,  Element.COMET);
        beats(Element.LEAF,   Element.VENOM);
        beats(Element.BEAST,  Element.LUNAR);
        beats(Element.LIGHT,  Element.SPIRIT, Element.NEBULA);
        beats(Element.DARK,   Element.SOLAR, Element.DREAM);
    }

    // any attacker element strong vs a defender element = 1.5x, any defender
    // element strong vs the attacker = 0.5x, both = 1x (single elements: as before)
    static double typeMult(List<Element> atk, List<Element> def) {
        boolean adv = false, res = false;
        for (Element a : atk) {
            for (Element d : def) {
                if (strong.get(a).contains(d)) adv = true;
                if (strong.get(d).contains(a)) res = true;
            }
        }
        if (adv && !res) return 1.5;
        if (res && !adv) return 0.5;
        return 1.0;
    }
}
