import java.io.*;
import java.util.*;

/**
 * Stats panel and My Beasts   (part 7 of 20)
 * Feature tags: [F18]
 * Where: main menu 3
 * This file extends GameData, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class StatsPanel extends GameData {

    // ===== [F18] STATS PANEL & MY BEASTS =====
    static void statsPanel(Beast b) {
        header(b.name.toUpperCase());
        row("Element: " + b.elFull());
        row("Rank   : " + b.starText() + " (" + b.stars + " star)");
        row("Level  : " + b.level + " / " + MAX_LEVEL);
        if (b.level >= MAX_LEVEL) {
            row("EXP    : MAX");
        } else {
            row("EXP    : " + b.exp + "/" + b.expToNext());
            row("         " + bar(b.exp, b.expToNext(), 19));
        }
        if (b.held != null) {
            row("Hold   : " + b.held.label);
            row("  " + b.held.d1);
            if (b.held.d2.length() > 0) row("  " + b.held.d2);
        } else {
            row("Hold   : -");
        }
        row("Effect : " + effectText(b));
        row("Strong : " + elementList(strongOf(b.els), 21));
        row("Weak to: " + elementList(weakOf(b.els), 21));
        List<Element> shown = b.hasForms() ? Arrays.asList(b.formEl) : b.els;
        for (Element e : shown) {
            if (passiveName(e) == null) continue;
            row(e + ": " + passiveName(e));
            for (String d : passiveDesc(e)) row("  " + d);
        }
        if (comboName(b.els) != null) {
            row("Combo  : " + comboName(b.els));
            for (String d : comboDesc(b.els)) row("  " + d);
        }
        if (b.hasForms()) {
            row("Aspects: " + b.elAllText().replace("/", " / "));
            row("Switches after each attack");
            row("Support: the other aspect");
            row("  follows up at " + SUPPORT_POWER + "% power.");
            row("  Light: " + BLIND_CHANCE + "% to blind foe.");
            row("  Dark : " + FEAR_CHANCE + "% to terrify foe.");
        }
        sep();
        row("HP  " + pad("" + b.maxHp, 4) + bar(b.maxHp, 300, 18));
        row("PAT " + pad("" + b.pAtk, 4) + bar(b.pAtk, 60, 18));
        row("PDF " + pad("" + b.pDef, 4) + bar(b.pDef, 60, 18));
        row("MAT " + pad("" + b.mAtk, 4) + bar(b.mAtk, 60, 18));
        row("MDF " + pad("" + b.mDef, 4) + bar(b.mDef, 60, 18));
        top();
    }

    static void myBeasts() {
        while (true) {
            header("MY BEASTS");
            if (team.isEmpty()) row("(none)");
            for (int i = 0; i < team.size(); i++) {
                row((i + 1) + ") " + team.get(i).shortLine());
            }
            sep();
            row("Number = view stats, 0 = back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n >= 1 && n <= team.size()) statsPanel(team.get(n - 1));
        }
    }

    // pick one of your beasts (null = back)
    static Beast chooseBeast() {
        header("CHOOSE YOUR BEAST");
        for (int i = 0; i < team.size(); i++) {
            row((i + 1) + ") " + team.get(i).shortLine());
        }
        sep();
        row("0) Back");
        askInput();
        int pick = readInt() - 1;
        if (pick < 0 || pick >= team.size()) return null;
        return team.get(pick);
    }
}
