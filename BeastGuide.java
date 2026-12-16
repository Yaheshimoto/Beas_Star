import java.io.*;
import java.util.*;

/**
 * Beast Guide   (part 14 of 20)
 * Feature tags: [F13]
 * Where: main menu 7
 * This file extends Badges, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class BeastGuide extends Badges {

    static void beastGuide() {
        while (true) {
            header("BEAST GUIDE");
            row("1) Star Beasts");
            row("2) Element Chart");
            row("3) Star Elements");
            row("0) Back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n == 1) guideList();
            else if (n == 2) elementChart();
            else if (n == 3) starChart();
        }
    }

    // stats panel; a two-form beast shows both of its forms
    static void guidePanel(Beast b) {
        statsPanel(b);
        if (b.hasForms()) {
            Beast alt = b.copyAt(1);
            alt.setForm((b.form + 1) % b.formName.length);
            statsPanel(alt);
        }
    }

    // every beast in the game, highest star first, with stats panels
    static void guideList() {
        List<Beast> all = new ArrayList<Beast>(pool);
        all.addAll(rarePool);
        Collections.sort(all, new Comparator<Beast>() {
            public int compare(Beast a, Beast b) { return b.stars - a.stars; }
        });
        while (true) {
            header("STAR BEASTS");
            int lastStars = -1;
            for (int i = 0; i < all.size(); i++) {
                Beast b = all.get(i);
                if (b.stars != lastStars) {
                    row("-- " + b.stars + " STAR --");
                    lastStars = b.stars;
                }
                row((i + 1) + ") " + b.nameAllText() + " " + b.elAllText());
            }
            sep();
            row("Number = stats, 0 = back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n >= 1 && n <= all.size()) guidePanel(all.get(n - 1));
        }
    }

    static void elementChart() {
        header("ELEMENT CHART");
        for (Element e : baseElements()) {
            List<Element> own = new ArrayList<Element>();
            for (Element x : strong.get(e)) if (!x.star) own.add(x);
            row(e + " > " + elementList(own));
            Status s = fxOf.get(e);
            if (s != null) row("   Effect: " + s.label + (s == Status.STURDY ? " (self)" : ""));
            else if (passiveName(e) != null) row("   Passive: " + passiveName(e));
            else row("   Effect: -");
        }
        sep();
        row("A > B: A deals 1.5x to B");
        row("B deals 0.5x back to A");
        row("Dual/triple: weak+strong = 1x");
        row("Each mix has its own Combo");
        row("passive (see Beast Guide).");
        row("Star elements: see chart 3.");
        top();
    }

    // the 12 constellation elements (each also beats / loses to base elements)
    static void starChart() {
        header("STAR ELEMENTS");
        for (Element e : Element.values()) {
            if (!e.star) continue;
            row(e + " > " + elementList(strong.get(e)));
            Status s = fxOf.get(e);
            if (s != null) row("   Effect: " + s.label);
            else if (passiveName(e) != null) row("   Passive: " + passiveName(e));
        }
        sep();
        row("Each beats 2 star + 1 base");
        row("element, and loses to 2");
        row("star + 1 base element.");
        row("Only Star Adventure beasts");
        row("use these elements.");
        top();
    }
}
