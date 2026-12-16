import java.io.*;
import java.util.*;

/**
 * Status effects and items   (part 4 of 20)
 * Feature tags: [F07], [F08]
 * Where: Burned, Frozen... / potions, hold items
 * This file extends Powers, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Effects extends Powers {

    // ===== [F07] STATUS EFFECTS =====
    enum Status {
        BURNED("Burned", "BRN"),
        SOAKED("Soaked", "SOK"),
        STUNNED("Stunned", "STN"),
        PARALYZED("Paralyzed", "PAR"),
        TERRIFIED("Terrified", "TER"),
        BLINDED("Blinded", "BLD"),
        STURDY("Sturdy", "STD"),
        POISONED("Poisoned", "PSN"),
        FROZEN("Frozen", "FRZ"),
        CONFUSED("Confused", "CNF");

        String label, code;
        Status(String l, String c) { label = l; code = c; }
    }

    // which status each element can cause when it hits
    static Map<Element, Status> fxOf = new HashMap<Element, Status>();
    static {
        fxOf.put(Element.WATER, Status.SOAKED);
        fxOf.put(Element.FIRE, Status.BURNED);
        fxOf.put(Element.EARTH, Status.STURDY);     // on self
        fxOf.put(Element.GROUND, Status.STUNNED);   // Quake
        fxOf.put(Element.LEAF, Status.PARALYZED);   // Vines
        fxOf.put(Element.BEAST, Status.TERRIFIED);  // Roar
        fxOf.put(Element.VENOM, Status.POISONED);   // Sting
        fxOf.put(Element.FROST, Status.FROZEN);     // Flash freeze
        fxOf.put(Element.DREAM, Status.CONFUSED);   // Lullaby
    }

    static final int FX_CHANCE = 30; // % chance per hit

    static int fxTurns(Status s) {
        switch (s) {
            case STUNNED: return 1;
            case FROZEN: return 2;
            case POISONED: return 4;
            case STURDY: return 4; // self buff, ticks right after the hit
            default: return 3;
        }
    }

    // ===== [F08] ITEMS =====
    // Consumables are used from the Bag (in battle, or Star Candy outside).
    // Hold items are given to one beast each and work while it holds them.
    static final int POTION_HEAL = 40;     // % max HP restored by a Star Potion
    static final int TONIC_BONUS = 30;     // % extra damage from a Power Tonic
    static final int TONIC_TURNS = 3;      // attacks the tonic lasts
    static final int FEATHER_HP = 50;      // % HP after a Phoenix Feather revive
    static final int CANDY_EXP = 60;       // EXP from a Star Candy
    static final int BAND_BONUS = 10;      // Power Band: % PAT / MAT
    static final int SHELL_BONUS = 15;     // Iron Shell: % PDF / MDF
    static final int RING_BONUS = 12;      // Vitality Ring: % max HP
    static final int CRUMBS_HEAL = 6;      // Sun Crumbs: % max HP per turn
    static final int LENS_CHANCE = 15;     // Sharp Lens: % critical chance
    static final int WARD_CHANCE = 50;     // Ward Charm: % to resist a status
    static final int GEM_BONUS = 20;       // Star Gem: % damage when super effective
    static final int FORTUNE_BONUS = 25;   // Fortune Charm: % extra fragments

    enum Item {
        // ----- consumables -----
        STAR_POTION("Star Potion", false, 40, "Restores " + POTION_HEAL + "% max HP.", "Uses your turn in battle."),
        NOVA_POTION("Nova Potion", false, 110, "Fully restores HP.", "Uses your turn in battle."),
        PURIFIER("Purifier", false, 50, "Cures every negative", "status effect."),
        POWER_TONIC("Power Tonic", false, 60, "+" + TONIC_BONUS + "% damage for " + TONIC_TURNS + " attacks.", "Battle only."),
        PHOENIX_FEATHER("Phoenix Feather", false, 120, "Rise again once at " + FEATHER_HP + "% HP", "if knocked out (battle)."),
        STAR_CANDY("Star Candy", false, 80, "Gives a beast " + CANDY_EXP + " EXP.", "Use outside battle."),
        // ----- hold items -----
        POWER_BAND("Power Band", true, 180, "+" + BAND_BONUS + "% PAT and MAT.", ""),
        IRON_SHELL("Iron Shell", true, 180, "+" + SHELL_BONUS + "% PDF and MDF.", ""),
        VITALITY_RING("Vitality Ring", true, 200, "+" + RING_BONUS + "% max HP.", ""),
        SUN_CRUMBS("Sun Crumbs", true, 220, "Heals " + CRUMBS_HEAL + "% max HP at the", "end of every turn."),
        SHARP_LENS("Sharp Lens", true, 240, LENS_CHANCE + "% chance for 1.5x", "critical damage."),
        WARD_CHARM("Ward Charm", true, 200, WARD_CHANCE + "% to shrug off a", "negative status."),
        STAR_GEM("Star Gem", true, 260, "+" + GEM_BONUS + "% damage when the hit", "is super effective."),
        FORTUNE_CHARM("Fortune Charm", true, 240, "+" + FORTUNE_BONUS + "% fragments from wins", "(constellations too).");

        String label, d1, d2;
        boolean hold;
        int price;
        Item(String label, boolean hold, int price, String d1, String d2) {
            this.label = label; this.hold = hold; this.price = price; this.d1 = d1; this.d2 = d2;
        }
    }
}
