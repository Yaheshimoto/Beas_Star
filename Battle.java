import java.io.*;
import java.util.*;

/**
 * Battle   (part 9 of 20)
 * Feature tags: [F24]
 * Where: main menu 1
 * This file extends BagShop, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Battle extends BagShop {

    // ===== [F24] BATTLE =====
    static void battlePanel(Beast me, Beast foe) {
        header("-- BATTLE --");
        row("FOE: " + foe.name + " Lv" + foe.level);
        row(foe.elFull() + " " + foe.starText());
        row("HP " + hpBar(foe.hp, foe.maxHp, 14) + " " + foe.hp);
        row("FX: " + foe.statusText());
        sep();
        row("YOU: " + me.name + " Lv" + me.level);
        row(me.elFull() + " " + me.starText());
        row("HP " + hpBar(me.hp, me.maxHp, 14) + " " + me.hp);
        row("FX: " + me.statusText());
        sep();
        row("1) Attack  2) Stats");
        row("3) Run     4) Bag");
        askInput();
    }

    static void hitText(Beast a, Beast t, int dmg) {
        if (dmg <= 0) {
            System.out.println(a.name + "'s attack missed " + t.name + "!");
        } else {
            System.out.println(a.name + " hits " + t.name + " for " + dmg + "!");
            if (a.lastMult > 1) System.out.println("  It's super effective!");
            if (a.lastMult < 1) System.out.println("  Not very effective...");
        }
        a.flushNotes();
    }

    // one beast's turn: check status, attack, maybe cause an effect, then tick
    static void takeTurn(Beast a, Beast d) {
        if (a.startTurn()) {
            int dmg = a.attack(d);
            hitText(a, d, dmg);
            if (d.alive() && dmg > 0) a.onHit(d);
            a.afterAttack();
            d.tryRevive(); // Spirit: Astraea's Return
            a.tryRevive();
        }
        if (!d.alive()) return;
        a.endTurn();
        a.tryRevive();
    }

    static final int LOSE = 0, WIN = 1, RAN = -1;

    // a legendary Star beast awakens at half HP: its attack rises
    static void enrage(Beast foe) {
        foe.pAtk = foe.pAtk * ENRAGE_PCT / 100;
        foe.mAtk = foe.mAtk * ENRAGE_PCT / 100;
        header("** STAR AWAKENS **");
        row(foe.name + " blazes with");
        row("starlight! Attack +" + (ENRAGE_PCT - 100) + "%");
        top();
    }

    // one full fight: returns WIN, LOSE or RAN
    static int fight(Beast me, Beast foe, boolean legend) {
        me.resetBattle();
        boolean enraged = false;
        while (me.alive() && foe.alive()) {
            battlePanel(me, foe);
            String c = in.nextLine().trim();
            if (c.equals("3")) {
                System.out.println("You ran away.");
                return RAN;
            }
            if (c.equals("2")) {
                statsPanel(me);
                continue;
            }
            if (c.equals("4")) {
                if (battleBag(me)) takeTurn(foe, me); // using an item costs your turn
                continue;
            }
            if (!c.equals("1")) continue;

            // the player always goes first
            takeTurn(me, foe);
            if (!me.alive() || !foe.alive()) break;
            if (legend && !enraged && foe.hp * 2 <= foe.maxHp) {
                enraged = true;
                enrage(foe);
            }
            takeTurn(foe, me);
        }
        return me.alive() ? WIN : LOSE;
    }

    static void battle() {
        Beast me = chooseBeast();
        if (me == null) return;

        Beast base = pool.get(rng.nextInt(pool.size()));
        int foeLvl = Math.max(1, Math.min(MAX_LEVEL, me.level + rng.nextInt(3) - 1));
        Beast foe = base.copyAt(foeLvl);
        System.out.println("\nBeast Master sends " + foe.name + " (Lv" + foe.level + ")!");

        int result = fight(me, foe, false);
        if (result == WIN) {
            int reward = withFortune(me, 20 + rng.nextInt(21) + foe.level * 2);
            int xp = foe.level * 8 + foe.stars * 5;
            fragments += reward;
            header("** VICTORY **");
            row("+" + reward + " star fragments");
            row("+" + xp + " EXP for " + me.name);
            top();
            me.gainExp(xp);
        } else if (result == LOSE) {
            System.out.println();
            top();
            title("DEFEATED...");
            top();
        }
        me.resetBattle();
    }
}
