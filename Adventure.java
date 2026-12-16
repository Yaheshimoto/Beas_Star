import java.io.*;
import java.util.*;

/**
 * Star Adventure   (part 12 of 20)
 * Feature tags: [F20]
 * Where: main menu 8
 * This file extends Puzzles, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Adventure extends Puzzles {

    // ===== [F20] STAR ADVENTURE =====
    // 12 constellations, each guarded by a legendary Star beast with its own
    // element. Solve the constellation's puzzle, beat its guardian, and win
    // the Star Badge. (Constants and the Constellation class: see GameData.java)
    static void initZodiac() {
        zodiac.add(new Constellation("Aries", "Chrysomal", "Golden Ram of the Fleece",
            "Riddle of the Ram", Element.METAL, 3, 5,
            "A ram of living gold guards the first star. Its horns ring like an anvil.",
            "  *-----*", "         \\", "          *", "           \\", "            *"));
        zodiac.add(new Constellation("Taurus", "Brontaur", "Thunder Bull of the Pleiades",
            "Charge of the Bull", Element.THUNDER, 3, 8,
            "The star-bull charges across the night. Where it stamps, thunder rolls.",
            " *               *", "  \\             /", "   *-----*-----*", "         |", "         *"));
        zodiac.add(new Constellation("Gemini", "Castollux", "Twin Gale of the Dioscuri",
            "Echo of the Twins", Element.WIND, 3, 11,
            "Twin brothers share one body of wind. Whisper to one and both will hear.",
            " *--*       *--*", " |  |       |  |", " *  *       *  *", " |          |", " *          *"));
        zodiac.add(new Constellation("Cancer", "Karkinax", "Moon Crab of the Tide",
            "Riddle of the Crab", Element.LUNAR, 4, 14,
            "A giant crab walks the edge of the tide. Its shell is the moon's own armor.",
            "   *       *", "    \\     /", "     *---*", "       |", "       *"));
        zodiac.add(new Constellation("Leo", "Regulion", "Sun Lion of the Sickle",
            "Royal Anagram", Element.SOLAR, 4, 17,
            "The lion who fell from the sun rules the summer sky. Its mane is a crown of light.",
            "    *--*", "   /    \\", "  *      *---*----*", "            \\   /", "             *-*"));
        zodiac.add(new Constellation("Virgo", "Astraela", "Spirit Maiden of the Harvest",
            "Harvest Order", Element.SPIRIT, 4, 20,
            "The harvest maiden left the earth for the stars. Her spirit cannot be silenced.",
            "  *     *", "   \\   /", "  *--*--*", "     |", "     *  Spica"));
        zodiac.add(new Constellation("Libra", "Zubenor", "Keeper of the Star Scales",
            "The Star Scales", Element.GRAVITY, 5, 22,
            "The scales weigh every beast in the sky. Nothing escapes their pull.",
            "        *", "       / \\", "      *   *", "      |   |", "      *---*"));
        zodiac.add(new Constellation("Scorpio", "Antarex", "Red Heart Scorpion",
            "Sting of the Scorpion", Element.VENOM, 5, 24,
            "The scorpion's heart burns red in the dark. One sting is all it needs.",
            " *--*--*", "       |", "       *", "        \\", "         *--*", "             \\", "              *"));
        zodiac.add(new Constellation("Sagittarius", "Chironyx", "Comet Archer Centaur",
            "The Hidden Star", Element.COMET, 5, 26,
            "A centaur archer rides between the stars. Its arrows fly like comets.",
            "    *--*", "   /    \\", "  *      *--*", "  |      |", "  *------*"));
        zodiac.add(new Constellation("Capricorn", "Aegiphon", "Frost Sea-Goat of Winter",
            "Frozen Peak", Element.FROST, 6, 27,
            "The sea-goat climbs the frozen peak of winter. Its breath turns stars to ice.",
            " *-------------*", "  \\           /", "   *----*----*", "    \\       /", "      *---*"));
        zodiac.add(new Constellation("Aquarius", "Ganymar", "Nebula Water-Bearer",
            "The Water Jars", Element.NEBULA, 6, 28,
            "The water-bearer pours a river of stardust. Nebulae drift from its jar.",
            " *     *", "  \\   / \\", "   *-*   *--*", "        /", "   *---*"));
        zodiac.add(new Constellation("Pisces", "Ichthyon", "Dream Fish of the Silver Cord",
            "Cipher of the Fish", Element.DREAM, 6, 30,
            "Two fish, bound by a silver cord, swim through dreams. Wake them if you can.",
            " *--*          *--*", "     \\        /", "      *------*", "       \\    /", "         *"));
    }

    static int badgeCount() {
        int n = 0;
        for (Constellation c : zodiac) if (c.badge) n++;
        return n;
    }

    static void printMap(Constellation c) {
        for (String l : c.map) row(l);
    }

    // the legendary guardian of a constellation
    static Beast legendOf(Constellation c) {
        int[] s = statsFor(c.stars, c.el);
        Beast b = new Beast(c.beast, new Element[]{c.el}, c.stars,
                s[0] * LEGEND_HP / 100, s[1], s[2], s[3], s[4]);
        b.level = c.level;
        b.recalc();
        b.hp = b.maxHp;
        return b;
    }

    static void adventureMenu() {
        while (true) {
            header("STAR ADVENTURE");
            row("Badges: " + badgeCount() + "/" + zodiac.size());
            sep();
            for (int i = 0; i < zodiac.size(); i++) {
                Constellation c = zodiac.get(i);
                row(pad((i + 1) + ")", 4) + (c.badge ? "*" : "-") + " " + pad(c.name, 11)
                        + " " + c.el.code + " Lv" + c.level);
            }
            sep();
            row("Number = explore, 0 = back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n >= 1 && n <= zodiac.size()) adventure(zodiac.get(n - 1), n - 1);
        }
    }

    static void adventure(Constellation c, int idx) {
        header(c.name.toUpperCase());
        printMap(c);
        sep();
        say(c.lore);
        sep();
        row("Guardian: " + c.beast);
        say(c.title);
        row("Element : " + c.el + " " + rep('*', c.stars));
        row("Level   : " + c.level);
        row("Trial   : " + c.trial);
        row("Badge   : " + (c.badge ? "EARNED" : "not yet"));
        sep();
        if (c.badge) row("1) Rematch (no puzzle)");
        else if (c.solved) row("1) Face the guardian");
        else row("1) Begin the trial");
        row("2) Guardian stats");
        row("0) Back");
        top();
        while (true) {
            System.out.print("> ");
            int n = readInt();
            if (n == 0) return;
            if (n == 2) {
                statsPanel(legendOf(c));
                continue;
            }
            if (n == 1) break;
        }

        if (team.isEmpty()) {
            System.out.println("Your roster is empty!");
            return;
        }
        venture(c);
        if (!c.badge && !c.solved) {
            int m = puzzle(c, idx);
            if (m < 0) {
                System.out.println("\nThe stars fall silent. Come back when you are ready.");
                return;
            }
            c.solved = true;
            c.mistakes = m;
            header("** SEAL BROKEN **");
            row("Mistakes: " + m);
            row(c.beast + " awakens!");
            top();
        }

        Beast me = chooseBeast();
        if (me == null) return;
        Beast foe = legendOf(c);
        System.out.println("\n" + c.beast + " descends from " + c.name + "!");
        int result = fight(me, foe, true);
        if (result == WIN) claimBadge(c, idx, me, foe);
        else if (result == LOSE) {
            header("THE STARS FADE...");
            row("The seal stays broken.");
            row("Train up and try again!");
            top();
        }
        me.resetBattle();
    }

    static void claimBadge(Constellation c, int idx, Beast me, Beast foe) {
        boolean first = !c.badge;
        int xp = foe.level * 8 + foe.stars * 5;
        int reward;
        List<Item> drops = new ArrayList<Item>();
        System.out.println();
        top();
        if (first) {
            c.badge = true;
            reward = BADGE_BASE + BADGE_STEP * idx;
            title("* STAR BADGE EARNED *");
            sep();
            title(c.name.toUpperCase() + " BADGE");
            printMap(c);
            sep();
            row("+" + reward + " star fragments");
            if (c.mistakes == 0) {
                reward += FLAWLESS_BONUS;
                row("Flawless puzzle! +" + FLAWLESS_BONUS);
            }
            xp *= 2;
            drops.add(randomItem(true));  // a hold item and two consumables
            drops.add(randomItem(false));
            drops.add(randomItem(false));
        } else {
            // a rematch pays more than a wild fight, and the bonus grows with the constellation
            reward = (20 + rng.nextInt(21) + foe.level * 2) * STAR_MULT + REMATCH_STEP * idx;
            xp = xp * 3 / 2;
            title("** REMATCH WON **");
            sep();
            row("+" + reward + " star fragments");
            if (rng.nextInt(100) < REMATCH_DROP) drops.add(randomItem(false));
            if (rng.nextInt(100) < REMATCH_HOLD_DROP) drops.add(randomItem(true));
        }
        int bonus = withFortune(me, reward) - reward;
        if (bonus > 0) {
            reward += bonus;
            row("Fortune Charm! +" + bonus);
        }
        fragments += reward;
        row("+" + xp + " EXP for " + me.name);
        if (first) row("Badges: " + badgeCount() + "/" + zodiac.size());
        for (Item it : drops) {
            addItem(it, 1);
            row("Item: " + it.label);
        }
        top();
        me.gainExp(xp);
        if (badgeCount() == zodiac.size() && !zodiacPaid) {
            zodiacPaid = true;
            fragments += ZODIAC_BONUS;
            header("*** ZODIAC MASTER ***");
            row("All 12 Star Badges!");
            row("+" + ZODIAC_BONUS + " star fragments");
            top();
            keyScene();
        }
    }
}
