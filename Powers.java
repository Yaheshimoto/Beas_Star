import java.io.*;
import java.util.*;

/**
 * Passives and element powers   (part 3 of 20)
 * Feature tags: [F03], [F04], [F05], [F06]
 * Where: Light/Dark, star powers, combos, Artami
 * This file extends Elements, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Powers extends Elements {

    // ===== [F03] PASSIVES (Light and Dark) =====
    static final int LIGHT_HEAL = 10;   // % max HP healed after each Light attack
    static final int DARK_PIERCE = 40;  // % of the target's defense ignored by Dark attacks

    // ===== [F04] STAR ELEMENT POWERS =====
    static final int CHARGE_EVERY = 3;    // METAL: every 3rd attack is a charge
    static final int CHARGE_BONUS = 50;   // METAL: % extra damage on a charge
    static final int HIDE_CHANCE = 25;    // THUNDER: % to paralyze whoever hits it
    static final int TWIN_CHANCE = 30;    // WIND: % to strike a second time
    static final int TWIN_POWER = 50;     // WIND: % power of the second strike
    static final int SHELL_CUT = 25;      // LUNAR: % less damage taken under 50% HP
    static final int PRIDE_BONUS = 20;    // SOLAR: % extra damage while above 50% HP
    static final int REVIVE_HP = 35;      // SPIRIT: % HP after rising again
    static final int SCALES_BONUS = 30;   // GRAVITY: % extra vs foes with more HP
    static final int CRIT_CHANCE = 20;    // COMET: % chance of double damage
    static final int VEIL_CHANCE = 20;    // NEBULA: % to dodge an attack
    static final int POISON_PCT = 6;      // VENOM: % max HP lost per turn
    static final int FROZEN_SKIP = 40;    // FROST: % a frozen beast can't move
    static final int CONFUSE_SELF = 30;   // DREAM: % a confused beast hurts itself

    static String passiveName(Element e) {
        switch (e) {
            case LIGHT:   return "Radiance";
            case DARK:    return "Shadow Pierce";
            case METAL:   return "Ram's Charge";
            case THUNDER: return "Bull Hide";
            case WIND:    return "Twin Gale";
            case LUNAR:   return "Hardened Shell";
            case SOLAR:   return "Royal Pride";
            case SPIRIT:  return "Astraea's Return";
            case GRAVITY: return "Scales Tip";
            case COMET:   return "Arrow of Fate";
            case NEBULA:  return "Stardust Veil";
            default:      return null;
        }
    }

    static String[] passiveDesc(Element e) {
        if (e == Element.LIGHT) {
            return new String[]{"After attacking, heals " + LIGHT_HEAL + "%", "HP and cures 1 status."};
        }
        if (e == Element.DARK) {
            return new String[]{"Attacks ignore " + DARK_PIERCE + "% of the", "target's defense."};
        }
        switch (e) {
            case METAL:
                return new String[]{"Every " + CHARGE_EVERY + "rd attack deals", "+" + CHARGE_BONUS + "% damage."};
            case THUNDER:
                return new String[]{HIDE_CHANCE + "% chance to paralyze", "any beast that hits it."};
            case WIND:
                return new String[]{TWIN_CHANCE + "% to strike again at", TWIN_POWER + "% power."};
            case LUNAR:
                return new String[]{"Takes " + SHELL_CUT + "% less damage", "while under 50% HP."};
            case SOLAR:
                return new String[]{"+" + PRIDE_BONUS + "% damage while HP", "is above 50%."};
            case SPIRIT:
                return new String[]{"Once per battle, rises", "again with " + REVIVE_HP + "% HP."};
            case GRAVITY:
                return new String[]{"+" + SCALES_BONUS + "% dmg vs foes with", "more HP left than it has."};
            case COMET:
                return new String[]{CRIT_CHANCE + "% chance of a double", "damage critical hit."};
            case NEBULA:
                return new String[]{VEIL_CHANCE + "% chance to dodge", "an attack completely."};
            default:
                return new String[0];
        }
    }

    // ===== [F05] COMBO PASSIVES (dual and triple element beasts) =====
    // Every dual/triple element mix has its own passive, on top of the
    // passives of its single elements (Light / Dark).
    static final int SCALD_BOTH = 100;      // % chance the 2nd status follows the 1st
    static final int SNARE_BONUS = 30;      // % extra damage vs Paralyzed / Terrified
    static final int QUAGMIRE_CHANCE = 20;  // % to stun a Soaked target
    static final int MOLTEN_RECOIL = 10;    // % of damage dealt reflected back
    static final int MOLTEN_BURN = 30;      // % chance the attacker is burned
    static final int BLOOM_HEAL = 8;        // % of damage dealt healed
    static final int STONEHIDE_CUT = 15;    // % less damage taken
    static final int GROWTH_STEP = 8;       // % damage per stack
    static final int GROWTH_MAX = 5;        // max stacks
    static final int ERUPT_CHANCE = 25;     // % chance to erupt
    static final int ERUPT_BONUS = 50;      // % extra damage when erupting
    static final int BLOOD_BONUS = 25;      // % extra damage vs targets under 50% HP
    static final int ROOTS_REGEN = 5;       // % max HP healed at end of turn
    static final int WILDFIRE_BONUS = 35;   // % extra damage vs Burned targets
    static final int WILDFIRE_BURN = 25;    // % extra chance to burn on hit

    static final Map<String, String[]> comboInfo = new HashMap<String, String[]>();
    static void combo(String name, String l1, String l2, Element... els) {
        comboInfo.put(comboKey(Arrays.asList(els)), new String[]{name, l1, l2});
    }
    static String comboKey(List<Element> els) {
        List<Element> sorted = new ArrayList<Element>(els);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (Element e : sorted) {
            if (sb.length() > 0) sb.append('+');
            sb.append(e.name());
        }
        return sb.toString();
    }
    static {
        combo("Scalding Steam", "A status you inflict brings",
              "its Burned/Soaked twin too.", Element.WATER, Element.FIRE);
        combo("Hunter's Snare", "+" + SNARE_BONUS + "% dmg vs Paralyzed or",
              "Terrified targets.", Element.LEAF, Element.BEAST);
        combo("Quagmire", QUAGMIRE_CHANCE + "% to stun a Soaked target",
              "you hit.", Element.GROUND, Element.WATER);
        combo("Molten Armor", "Attackers take " + MOLTEN_RECOIL + "% recoil,",
              MOLTEN_BURN + "% to be burned.", Element.FIRE, Element.EARTH);
        combo("Spring Bloom", "Heals " + BLOOM_HEAL + "% of the damage",
              "you deal.", Element.LEAF, Element.WATER);
        combo("Stonehide", "Takes " + STONEHIDE_CUT + "% less damage",
              "from all attacks.", Element.EARTH, Element.BEAST);
        combo("Primal Growth", "Each attack: +" + GROWTH_STEP + "% dmg, stacks",
              "up to " + GROWTH_MAX + "x for the battle.", Element.LEAF, Element.BEAST, Element.EARTH);
        combo("Eruption", ERUPT_CHANCE + "% to erupt: +" + ERUPT_BONUS + "% dmg.",
              "", Element.FIRE, Element.GROUND, Element.EARTH);
        combo("Blood in the Water", "+" + BLOOD_BONUS + "% dmg vs targets under",
              "50% HP.", Element.WATER, Element.BEAST);
        combo("Ancient Roots", "Heals " + ROOTS_REGEN + "% HP each turn,",
              "immune to Burned.", Element.LEAF, Element.EARTH, Element.WATER);
        combo("Wildfire", "+" + WILDFIRE_BONUS + "% dmg vs Burned; hits",
              "also " + WILDFIRE_BURN + "% to burn.", Element.FIRE, Element.BEAST, Element.LEAF);
    }

    static String comboName(List<Element> els) {
        if (els.size() < 2) return null;
        String[] i = comboInfo.get(comboKey(els));
        return i == null ? null : i[0];
    }

    static String[] comboDesc(List<Element> els) {
        String[] i = comboInfo.get(comboKey(els));
        if (i == null) return new String[0];
        return i[2].length() == 0 ? new String[]{i[1]} : new String[]{i[1], i[2]};
    }

    // ===== [F06] ARTAMI SUPPORT (Light and Dark back each other up) =====
    static final int SUPPORT_POWER = 40;   // % power of the follow-up strike
    static final int BLIND_CHANCE = 35;    // % the Light follow-up blinds the target
    static final int FEAR_CHANCE = 35;     // % the Dark follow-up terrifies the target
    static final int BLIND_MISS = 40;      // % a blinded beast misses its turn
}
