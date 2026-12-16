import java.io.*;
import java.util.*;

/**
 * Status Guide   (part 15 of 20)
 * Feature tags: [F14]
 * Where: main menu 4
 * This file extends BeastGuide, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class StatusGuide extends BeastGuide {

    // ===== [F14] STATUS GUIDE =====
    static void statusGuide() {
        header("STATUS GUIDE");
        row("BRN Burned: lose 8% HP/turn");
        row("SOK Soaked: take +25% dmg");
        row("STN Stunned: skip next turn");
        row("PAR Paralyzed: 25% no move");
        row("TER Terrified: attack -25%");
        row("STD Sturdy: own PDF +50%");
        row("BLD Blinded: " + BLIND_MISS + "% to miss");
        row("PSN Poisoned: lose " + POISON_PCT + "% HP/turn");
        row("FRZ Frozen: " + FROZEN_SKIP + "% no move");
        row("CNF Confused: " + CONFUSE_SELF + "% self-hit");
        sep();
        row("Hits have a " + FX_CHANCE + "% chance to");
        row("cause the element's effect.");
        row("Number = turns left.");
        top();
    }
}
