import java.io.*;
import java.util.*;

/**
 * The ending: Star Key, Cosmic Door, the Creator   (part 10 of 20)
 * Feature tags: [F22]
 * Where: main menu 12 (after 12 badges)
 * This file extends Battle, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Ending extends Battle {

    // ===== [F22] THE ENDING: STAR KEY, COSMIC DOOR, THE CREATOR =====
    // All 12 badges -> golden key -> main menu 12) Cosmic Door -> fight Eternyx.
    // Each win over it raises "ascension" (saved in beaststar.sav).
    static final String CREATOR_NAME = "Eternyx";
    static final int CREATOR_HP = 90;      // % of a normal 6-star's HP
    static final int CREATOR_ATK = 80;     // % of a normal 6-star's attack and defense
    static final int ASCEND_STEP = 15;      // % stronger after every defeat
    static final int CREATOR_BONUS = 5000;  // fragments for the first victory
    static int ascension = 0;               // times the Creator has been defeated

    static void scene(String heading, String... paras) {
        header(heading);
        for (String p : paras) say(p);
        top();
        more();
    }

    // the 12 badges become a key and call down the door
    static void keyScene() {
        more();
        scene("THE STAR KEY",
            "Twelve badges rise from your bag and spin, Aries to Pisces, in a ring of light.",
            "They melt together and harden into one golden KEY shaped like a star.");
        scene("A DOOR IN THE SKY",
            "The night splits. A tall door of black glass drifts down and hangs in the air, humming.",
            "The key pulls toward it. Something beyond has been waiting for you.",
            "Main menu > 12) Cosmic Door");
    }

    static final String[] DOOR_ART = {
        "      _____________",
        "     |  *  *  *  * |",
        "     |  _________  |",
        "     | |    |    | |",
        "     | |    |  o | |",
        "     | |____|____| |",
        "     |_____________|"
    };

    // the Creator of the Cosmos: Dark + Spirit (pierces armor, rises once more)
    static Beast creatorBeast() {
        int[] s = statsFor(6, Element.DARK, Element.SPIRIT);
        int up = 100 + ASCEND_STEP * ascension;
        Beast b = new Beast(CREATOR_NAME, new Element[]{Element.DARK, Element.SPIRIT}, 6,
                s[0] * CREATOR_HP / 100 * up / 100, s[1] * CREATOR_ATK / 100 * up / 100,
                s[2] * CREATOR_ATK / 100 * up / 100, s[3] * CREATOR_ATK / 100 * up / 100,
                s[4] * CREATOR_ATK / 100 * up / 100);
        b.level = MAX_LEVEL;
        b.recalc();
        b.hp = b.maxHp;
        return b;
    }

    static void cosmicDoor() {
        header("THE COSMIC DOOR");
        for (String l : DOOR_ART) row(l);
        sep();
        if (ascension == 0) {
            say("The Star Key turns by itself. The door opens on a sea of unborn stars.");
            say("A voice older than light: \"I made every constellation you crossed, and every beast, and you. Prove you are more than my story.\"");
        } else {
            say(CREATOR_NAME + " waits, stronger than before: \"Again. Higher.\"");
            row("Ascension: " + ascension);
        }
        sep();
        row(CREATOR_NAME + "  DA SP  Lv" + MAX_LEVEL);
        row("1) Challenge the Creator");
        row("2) Creator stats");
        row("0) Back");
        top();
        while (true) {
            System.out.print("> ");
            int n = readInt();
            if (n == 0) return;
            if (n == 2) { statsPanel(creatorBeast()); continue; }
            if (n == 1) break;
        }
        if (team.isEmpty()) {
            System.out.println("Your roster is empty!");
            return;
        }
        Beast me = chooseBeast();
        if (me == null) return;
        Beast foe = creatorBeast();
        System.out.println("\n" + CREATOR_NAME + " rises from the dark between stars!");
        int result = fight(me, foe, true);
        if (result == WIN) creatorVictory(me);
        else if (result == LOSE) {
            header("THE DOOR CLOSES...");
            row("The Creator is not done");
            row("with you. Train and return!");
            top();
        }
        me.resetBattle();
    }

    static void creatorVictory(Beast me) {
        boolean first = ascension == 0;
        ascension++;
        if (first) {
            scene("THE CREATOR FALLS",
                "The sea of unborn stars goes quiet. " + CREATOR_NAME + " kneels, and for the first time, smiles.",
                "\"So the made has outgrown the maker.\"");
            scene("GREATER HEIGHTS",
                "\"I wrote twelve guardians to keep the cosmos in order. I never wrote anyone who would climb to my door.\"",
                "The Star Key unravels into a ladder of light that rises past the last star.",
                "\"Go higher, Beast Master. There is more sky than I ever finished.\"");
            System.out.println();
            top();
            title("B E A S T   S T A R");
            title("~ THE END ~");
            sep();
            row("Thank you for playing!");
            row("The door stays open...");
            top();
            more();
        }
        int reward = first ? CREATOR_BONUS : 1000 + 500 * ascension;
        reward = withFortune(me, reward);
        int xp = 600 + 100 * ascension;
        fragments += reward;
        List<Item> drops = new ArrayList<Item>();
        drops.add(randomItem(true));
        if (first) { drops.add(randomItem(true)); drops.add(randomItem(false)); drops.add(randomItem(false)); }
        header(first ? "** COSMIC CHAMPION **" : "** ASCENSION " + ascension + " **");
        if (!first) row(CREATOR_NAME + " grows stronger!");
        row("+" + reward + " star fragments");
        row("+" + xp + " EXP for " + me.name);
        for (Item it : drops) {
            addItem(it, 1);
            row("Item: " + it.label);
        }
        top();
        me.gainExp(xp);
    }
}
