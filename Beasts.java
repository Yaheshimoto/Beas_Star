import java.io.*;
import java.util.*;

/**
 * The Beast class and stat profiles   (part 5 of 20)
 * Feature tags: [F09], [F02]
 * Where: attack, damage, EXP, stats by star rank
 * This file extends Effects, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class Beasts extends Effects {

    // ===== [F09] BEAST =====
    static final int MAX_LEVEL = 30;

    static class Beast {
        String name; Element el; int stars;           // el = main element
        List<Element> els = new ArrayList<Element>(); // all its elements (1 to 3)
        // two-form beast (Artami): element and stats swap after every attack
        String[] formName; Element[] formEl; int[][] formStat; int form = 0;
        int level = 1, exp = 0;
        int bHp, bPa, bPd, bMa, bMd;           // base stats (level 1)
        int hp, maxHp, pAtk, pDef, mAtk, mDef; // current stats
        double lastMult = 1.0;
        int stacks = 0;                       // Primal Growth stacks (this battle)
        int lastDmg = 0; Beast lastTarget = null;
        int swings = 0;                       // Ram's Charge counter (this battle)
        boolean revived = false;              // Astraea's Return used (this battle)
        Item held = null;                     // hold item (one per beast)
        int boost = 0;                        // Power Tonic attacks left (this battle)
        boolean feather = false;              // Phoenix Feather active (this battle)
        List<String> notes = new ArrayList<String>();
        Map<Status, Integer> fx = new EnumMap<Status, Integer>(Status.class);

        Beast(String n, Element e, int s, int hp, int pa, int pd, int ma, int md) {
            this(n, new Element[]{e}, s, hp, pa, pd, ma, md);
        }

        Beast(String n, Element[] es, int s, int hp, int pa, int pd, int ma, int md) {
            name = n; stars = s;
            els.addAll(Arrays.asList(es));
            el = els.get(0);
            bHp = hp; bPa = pa; bPd = pd; bMa = ma; bMd = md;
            recalc();
            this.hp = maxHp;
        }

        // each level adds 12% of base stats
        void recalc() {
            double f = 1 + 0.12 * (level - 1);
            maxHp = (int) (bHp * f);
            pAtk = (int) (bPa * f);
            pDef = (int) (bPd * f);
            mAtk = (int) (bMa * f);
            mDef = (int) (bMd * f);
            if (held == Item.VITALITY_RING) maxHp = maxHp * (100 + RING_BONUS) / 100;
        }

        int expToNext() { return 20 + level * 10; }

        Beast copyAt(int lvl) {
            Beast b = new Beast(name, els.toArray(new Element[0]), stars, bHp, bPa, bPd, bMa, bMd);
            b.formName = formName; b.formEl = formEl; b.formStat = formStat; b.form = form;
            b.level = lvl;
            b.recalc();
            b.hp = b.maxHp;
            return b;
        }

        boolean alive() { return hp > 0; }

        // full heal and clear everything that only lasts for one battle
        void resetBattle() {
            fx.clear();
            stacks = 0;
            swings = 0;
            revived = false;
            boost = 0;
            feather = false;
            resetForm();
            hp = maxHp;
        }

        // Spirit: Astraea's Return (once per battle), then a Phoenix Feather
        void tryRevive() {
            if (alive()) return;
            if (!revived && els.contains(Element.SPIRIT)) {
                revived = true;
                fx.clear();
                hp = Math.max(1, maxHp * REVIVE_HP / 100);
                System.out.println("  Astraea's Return! " + name + " rises again with " + hp + " HP!");
            } else if (feather) {
                feather = false;
                fx.clear();
                hp = Math.max(1, maxHp * FEATHER_HP / 100);
                System.out.println("  Phoenix Feather! " + name + " rises again with " + hp + " HP!");
            }
        }

        // ----- status helpers -----
        boolean has(Status s) { return fx.containsKey(s); }

        // true if this beast's dual/triple passive is the named one
        boolean combo(String n) { return n.equals(comboName(els)); }

        void flushNotes() {
            for (String n : notes) System.out.println("  " + n);
            notes.clear();
        }

        int effPAtk() {
            int v = has(Status.TERRIFIED) ? pAtk * 3 / 4 : pAtk;
            return held == Item.POWER_BAND ? v * (100 + BAND_BONUS) / 100 : v;
        }
        int effMAtk() {
            int v = has(Status.TERRIFIED) ? mAtk * 3 / 4 : mAtk;
            return held == Item.POWER_BAND ? v * (100 + BAND_BONUS) / 100 : v;
        }
        int effPDef() {
            int v = has(Status.STURDY) ? pDef * 3 / 2 : pDef;
            return held == Item.IRON_SHELL ? v * (100 + SHELL_BONUS) / 100 : v;
        }
        int effMDef() {
            return held == Item.IRON_SHELL ? mDef * (100 + SHELL_BONUS) / 100 : mDef;
        }

        void addStatus(Status s, int turns) {
            if (s == Status.BURNED && combo("Ancient Roots")) {
                System.out.println("  Ancient Roots! " + name + " can't be burned.");
                return;
            }
            if (held == Item.WARD_CHARM && s != Status.STURDY && rng.nextInt(100) < WARD_CHANCE) {
                System.out.println("  Ward Charm! " + name + " shrugs off " + s.label.toLowerCase() + ".");
                return;
            }
            boolean already = has(s);
            fx.put(s, turns);
            if (already) {
                System.out.println("  " + name + "'s " + s.label.toLowerCase() + " was refreshed.");
                return;
            }
            switch (s) {
                case BURNED:    System.out.println("  " + name + " is burned!"); break;
                case SOAKED:    System.out.println("  " + name + " is soaked! Takes more damage."); break;
                case STUNNED:   System.out.println("  " + name + " is stunned!"); break;
                case PARALYZED: System.out.println("  " + name + " is paralyzed!"); break;
                case TERRIFIED: System.out.println("  " + name + " is terrified! Attack drops."); break;
                case BLINDED:   System.out.println("  " + name + " is blinded! Attacks may miss."); break;
                case STURDY:    System.out.println("  " + name + " turns sturdy! Defense up."); break;
                case POISONED:  System.out.println("  " + name + " is poisoned!"); break;
                case FROZEN:    System.out.println("  " + name + " is frozen solid!"); break;
                case CONFUSED:  System.out.println("  " + name + " is confused!"); break;
            }
        }

        // called after a successful hit
        void onHit(Beast t) {
            Element e = els.get(rng.nextInt(els.size())); // one of its elements acts
            Status s = fxOf.get(e);
            if (s != null && rng.nextInt(100) < FX_CHANCE) {
                if (s == Status.STURDY) {
                    addStatus(s, fxTurns(s));              // buff on itself
                } else {
                    t.addStatus(s, fxTurns(s));            // effect on the target
                    if (combo("Scalding Steam") && rng.nextInt(100) < SCALD_BOTH) {
                        Status twin = s == Status.BURNED ? Status.SOAKED
                                    : s == Status.SOAKED ? Status.BURNED : null;
                        if (twin != null) {
                            System.out.println("  Scalding Steam! " + name + " scalds twice.");
                            t.addStatus(twin, fxTurns(twin));
                        }
                    }
                }
            }
            // combo passives that trigger on a hit
            if (combo("Quagmire") && t.has(Status.SOAKED) && !t.has(Status.STUNNED)
                    && rng.nextInt(100) < QUAGMIRE_CHANCE) {
                System.out.println("  Quagmire! " + t.name + " sinks into the mud.");
                t.addStatus(Status.STUNNED, fxTurns(Status.STUNNED));
            }
            if (combo("Wildfire") && rng.nextInt(100) < WILDFIRE_BURN) {
                System.out.println("  Wildfire! " + t.name + " catches fire.");
                t.addStatus(Status.BURNED, fxTurns(Status.BURNED));
            }
        }

        // Two-aspect support: the aspect that did NOT just attack follows up.
        //   Dark attacked  -> Light follows up (chance to blind)
        //   Light attacked -> Dark follows up  (pierces defense, chance to terrify)
        void supportStrike(Beast t) {
            int other = (form + 1) % formName.length;
            Element se = formEl[other];
            double f = 1 + 0.12 * (level - 1);
            int pd = t.effPDef() / 2, md = t.effMDef() / 2;
            if (se == Element.DARK) { // Shadow Pierce also applies to the Dark follow-up
                pd = pd * (100 - DARK_PIERCE) / 100;
                md = md * (100 - DARK_PIERCE) / 100;
            }
            int phys = (int) (formStat[other][0] * f) - pd;
            int magic = (int) (formStat[other][2] * f) - md;
            double mult = typeMult(Arrays.asList(se), t.els);
            if (t.has(Status.SOAKED)) mult *= 1.25;
            double roll = 0.9 + rng.nextDouble() * 0.2;
            int dmg = (int) (Math.max(1, Math.max(phys, magic)) * mult * roll * SUPPORT_POWER / 100.0);
            if (dmg < 1) dmg = 1;
            t.hp = Math.max(0, t.hp - dmg);
            if (se == Element.LIGHT) {
                System.out.println("  Light follows up! Radiant flash hits " + t.name + " for " + dmg + "!");
                if (t.alive() && rng.nextInt(100) < BLIND_CHANCE) t.addStatus(Status.BLINDED, fxTurns(Status.BLINDED));
            } else {
                System.out.println("  Dark follows up! Shadow lash hits " + t.name + " for " + dmg + "!");
                if (t.alive() && rng.nextInt(100) < FEAR_CHANCE) t.addStatus(Status.TERRIFIED, fxTurns(Status.TERRIFIED));
            }
        }

        // passives after this beast attacks; a two-form beast then swaps form
        void afterAttack() {
            flushNotes();
            if (combo("Spring Bloom") && lastDmg > 0) {      // heal from damage dealt
                int heal = Math.min(Math.max(1, lastDmg * BLOOM_HEAL / 100), maxHp - hp);
                if (heal > 0) {
                    hp += heal;
                    System.out.println("  Spring Bloom! " + name + " heals " + heal + " HP.");
                }
            }
            if (combo("Primal Growth") && stacks < GROWTH_MAX) {
                stacks++;
                System.out.println("  Primal Growth! " + name + " grows stronger (x" + stacks + ").");
            }
            if (lastTarget != null && lastTarget.combo("Molten Armor") && lastDmg > 0) {
                int recoil = Math.max(1, lastDmg * MOLTEN_RECOIL / 100);
                hp = Math.max(1, hp - recoil); // recoil never knocks the attacker out
                System.out.println("  Molten Armor! " + name + " takes " + recoil + " recoil.");
                if (lastTarget.alive() && rng.nextInt(100) < MOLTEN_BURN) addStatus(Status.BURNED, fxTurns(Status.BURNED));
            }
            if (els.contains(Element.WIND) && lastTarget != null && lastTarget.alive()
                    && lastDmg > 0 && rng.nextInt(100) < TWIN_CHANCE) { // Twin Gale
                int extra = Math.max(1, lastDmg * TWIN_POWER / 100);
                lastTarget.hp = Math.max(0, lastTarget.hp - extra);
                System.out.println("  Twin Gale! A second gust hits " + lastTarget.name + " for " + extra + "!");
            }
            if (lastTarget != null && lastTarget.els.contains(Element.THUNDER) && lastDmg > 0
                    && rng.nextInt(100) < HIDE_CHANCE) { // Bull Hide
                System.out.println("  Bull Hide! Static crackles over " + name + ".");
                addStatus(Status.PARALYZED, fxTurns(Status.PARALYZED));
            }
            if (els.contains(Element.LIGHT)) { // Light passive: Radiance
                int heal = Math.min(Math.max(1, maxHp * LIGHT_HEAL / 100), maxHp - hp);
                if (heal > 0) {
                    hp += heal;
                    System.out.println("  Radiance! " + name + " heals " + heal + " HP.");
                }
                List<Status> bad = new ArrayList<Status>();
                for (Status s : fx.keySet()) {
                    if (s != Status.STURDY) bad.add(s);
                }
                if (!bad.isEmpty()) {
                    Status c = bad.get(rng.nextInt(bad.size()));
                    fx.remove(c);
                    System.out.println("  " + name + " is cleansed of " + c.label.toLowerCase() + ".");
                }
            }
            if (els.contains(Element.DARK)) { // Dark passive: Shadow Pierce (used in attack)
                System.out.println("  Shadow Pierce! " + name + " cuts through defense.");
            }
            if (hasForms() && lastTarget != null && lastTarget.alive()) supportStrike(lastTarget);
            lastTarget = null;
            lastDmg = 0;
            if (hasForms()) switchForm();
        }

        // returns false if this beast can't act this turn
        boolean startTurn() {
            if (has(Status.STUNNED)) {
                fx.remove(Status.STUNNED);
                System.out.println(name + " is stunned and can't move!");
                return false;
            }
            if (has(Status.PARALYZED) && rng.nextInt(100) < 25) {
                System.out.println(name + " is paralyzed and can't move!");
                return false;
            }
            if (has(Status.BLINDED) && rng.nextInt(100) < BLIND_MISS) {
                System.out.println(name + " is blinded and misses!");
                return false;
            }
            if (has(Status.FROZEN) && rng.nextInt(100) < FROZEN_SKIP) {
                System.out.println(name + " is frozen and can't move!");
                return false;
            }
            if (has(Status.CONFUSED) && rng.nextInt(100) < CONFUSE_SELF) {
                int d = Math.max(1, maxHp * 10 / 100);
                hp = Math.max(1, hp - d); // never knocks itself out
                System.out.println(name + " is confused and hurts itself! -" + d);
                return false;
            }
            return true;
        }

        // burn damage and countdown of effects
        void endTurn() {
            if (held == Item.SUN_CRUMBS && hp < maxHp) {
                int heal = Math.min(Math.max(1, maxHp * CRUMBS_HEAL / 100), maxHp - hp);
                hp += heal;
                System.out.println(name + " nibbles Sun Crumbs. +" + heal);
            }
            if (combo("Ancient Roots") && hp < maxHp) {
                int heal = Math.min(Math.max(1, maxHp * ROOTS_REGEN / 100), maxHp - hp);
                hp += heal;
                System.out.println(name + " draws life from its roots! +" + heal);
            }
            if (has(Status.BURNED)) {
                int d = Math.max(1, maxHp * 8 / 100);
                hp = Math.max(0, hp - d);
                System.out.println(name + " is hurt by its burn! -" + d);
            }
            if (has(Status.POISONED)) {
                int d = Math.max(1, maxHp * POISON_PCT / 100);
                hp = Math.max(0, hp - d);
                System.out.println(name + " is hurt by poison! -" + d);
            }
            if (!alive()) return;
            if (boost > 0 && --boost == 0) System.out.println(name + "'s tonic wore off.");
            List<Status> keys = new ArrayList<Status>(fx.keySet());
            for (Status s : keys) {
                if (s == Status.STUNNED) continue; // removed in startTurn
                int left = fx.get(s) - 1;
                if (left <= 0) {
                    fx.remove(s);
                    System.out.println(name + " is no longer " + s.label.toLowerCase() + ".");
                } else {
                    fx.put(s, left);
                }
            }
        }

        String statusText() {
            if (fx.isEmpty()) return "-";
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Status, Integer> e : fx.entrySet()) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(e.getKey().code).append('(').append(e.getValue()).append(')');
            }
            return sb.toString();
        }

        int attack(Beast t) {
            if (t.els.contains(Element.NEBULA) && rng.nextInt(100) < VEIL_CHANCE) { // Stardust Veil
                lastMult = 1.0;
                lastDmg = 0; lastTarget = t;
                notes.add("Stardust Veil! " + t.name + " fades like mist.");
                return 0;
            }
            double type = typeMult(els, t.els);
            lastMult = type;
            double mult = type;
            if (t.has(Status.SOAKED)) mult *= 1.25;
            // --- items ---
            if (boost > 0) mult *= 1 + TONIC_BONUS / 100.0;
            if (held == Item.STAR_GEM && type > 1) mult *= 1 + GEM_BONUS / 100.0;
            if (held == Item.SHARP_LENS && rng.nextInt(100) < LENS_CHANCE) {
                mult *= 1.5;
                notes.add("Sharp Lens! A critical hit.");
            }
            // --- combo passives: attacker side ---
            if (combo("Hunter's Snare") && (t.has(Status.PARALYZED) || t.has(Status.TERRIFIED))) {
                mult *= 1 + SNARE_BONUS / 100.0;
                notes.add("Hunter's Snare! " + t.name + " can't escape.");
            }
            if (combo("Blood in the Water") && t.hp * 2 < t.maxHp) {
                mult *= 1 + BLOOD_BONUS / 100.0;
                notes.add("Blood in the Water! " + name + " goes feral.");
            }
            if (combo("Wildfire") && t.has(Status.BURNED)) {
                mult *= 1 + WILDFIRE_BONUS / 100.0;
                notes.add("Wildfire! The flames feed " + name + ".");
            }
            if (combo("Primal Growth") && stacks > 0) {
                mult *= 1 + GROWTH_STEP * stacks / 100.0;
            }
            if (combo("Eruption") && rng.nextInt(100) < ERUPT_CHANCE) {
                mult *= 1 + ERUPT_BONUS / 100.0;
                notes.add("Eruption! " + name + " blasts with magma.");
            }
            // --- combo passives: defender side ---
            if (t.combo("Stonehide")) mult *= (100 - STONEHIDE_CUT) / 100.0;
            // --- star element powers ---
            if (els.contains(Element.METAL)) {
                swings++;
                if (swings % CHARGE_EVERY == 0) {
                    mult *= 1 + CHARGE_BONUS / 100.0;
                    notes.add("Ram's Charge! " + name + " crashes in.");
                }
            }
            if (els.contains(Element.SOLAR) && hp * 2 > maxHp) {
                mult *= 1 + PRIDE_BONUS / 100.0;
            }
            if (els.contains(Element.GRAVITY) && t.hp > hp) {
                mult *= 1 + SCALES_BONUS / 100.0;
                notes.add("Scales Tip! " + name + " bears down.");
            }
            if (els.contains(Element.COMET) && rng.nextInt(100) < CRIT_CHANCE) {
                mult *= 2;
                notes.add("Arrow of Fate! A critical hit.");
            }
            if (t.els.contains(Element.LUNAR) && t.hp * 2 < t.maxHp) {
                mult *= (100 - SHELL_CUT) / 100.0;
            }
            int pd = t.effPDef() / 2;
            int md = t.effMDef() / 2;
            if (els.contains(Element.DARK)) { // Dark passive: Shadow Pierce
                pd = pd * (100 - DARK_PIERCE) / 100;
                md = md * (100 - DARK_PIERCE) / 100;
            }
            int phys = effPAtk() - pd;
            int magic = effMAtk() - md;
            double roll = 0.9 + rng.nextDouble() * 0.2;
            int dmg = (int) (Math.max(1, Math.max(phys, magic)) * mult * roll);
            if (dmg < 1) dmg = 1;
            t.hp = Math.max(0, t.hp - dmg);
            lastDmg = dmg; lastTarget = t;
            return dmg;
        }

        // returns true if leveled up at least once
        boolean gainExp(int amt) {
            if (level >= MAX_LEVEL) return false;
            exp += amt;
            boolean up = false;
            while (exp >= expToNext() && level < MAX_LEVEL) {
                int[] old = {maxHp, pAtk, pDef, mAtk, mDef};
                exp -= expToNext();
                level++;
                recalc();
                hp = maxHp;
                up = true;
                header("** LEVEL UP! **");
                row(name + " is now Lv " + level);
                row("HP  " + old[0] + " -> " + maxHp);
                row("PAT " + old[1] + " -> " + pAtk);
                row("PDF " + old[2] + " -> " + pDef);
                row("MAT " + old[3] + " -> " + mAtk);
                row("MDF " + old[4] + " -> " + mDef);
                top();
            }
            if (level >= MAX_LEVEL) exp = 0;
            return up;
        }

        String starText() {
            return rep('*', stars);
        }

        // ----- elements and forms -----
        boolean hasForms() { return formName != null; }

        // switch to form i: name, element and stats change, HP stays
        void setForm(int i) {
            form = i;
            name = formName[i];
            el = formEl[i];
            els.clear();
            els.add(el);
            bPa = formStat[i][0]; bPd = formStat[i][1];
            bMa = formStat[i][2]; bMd = formStat[i][3];
            recalc();
        }

        void switchForm() {
            String old = name;
            setForm((form + 1) % formName.length);
            if (old.equals(name)) System.out.println("  " + name + " shifts to its " + el + " aspect!");
            else System.out.println("  " + old + " becomes " + name + " (" + el + ")!");
        }

        void resetForm() {
            if (hasForms() && form != 0) setForm(0);
        }

        // for lists: full name for one element, 2-letter codes for several
        String elText() {
            if (els.size() == 1) return el.toString();
            StringBuilder sb = new StringBuilder();
            for (Element e : els) {
                if (sb.length() > 0) sb.append('/');
                sb.append(e.code);
            }
            return sb.toString();
        }

        // for panels: full element names
        String elFull() {
            StringBuilder sb = new StringBuilder();
            for (Element e : els) {
                if (sb.length() > 0) sb.append('/');
                sb.append(e);
            }
            return sb.toString();
        }

        // for the Beast Guide: every form at once (only matters for two-form beasts)
        String nameAllText() {
            if (!hasForms()) return name;
            StringBuilder sb = new StringBuilder();
            for (String f : formName) {
                if (sb.indexOf(f) >= 0) continue; // same name in every form
                if (sb.length() > 0) sb.append('/');
                sb.append(f);
            }
            return sb.toString();
        }

        String elAllText() {
            if (!hasForms()) return elText();
            StringBuilder sb = new StringBuilder();
            for (Element e : formEl) {
                if (sb.length() > 0) sb.append('/');
                sb.append(e.code);
            }
            return sb.toString();
        }

        // overall strength score from current stats
        int power() { return maxHp / 5 + pAtk + pDef + mAtk + mDef; }

        String shortLine() {
            return name + " " + elText() + " " + stars + "* Lv" + level;
        }
    }

    // ===== [F02] ELEMENT STATS =====
    // Each element leans towards different stats: HP, PAtk, PDef, MAtk, MDef.
    // Every profile adds up to 5.0, so no element is stronger overall.
    static Map<Element, double[]> profile = new EnumMap<Element, double[]>(Element.class);
    static {
        profile.put(Element.WATER,  new double[]{1.0, 0.8, 0.9, 1.3, 1.0});
        profile.put(Element.FIRE,   new double[]{0.9, 1.0, 0.7, 1.5, 0.9});
        profile.put(Element.LEAF,   new double[]{1.1, 0.9, 1.0, 0.9, 1.1});
        profile.put(Element.GROUND, new double[]{1.1, 1.4, 1.0, 0.7, 0.8});
        profile.put(Element.EARTH,  new double[]{1.3, 0.8, 1.5, 0.6, 0.8});
        profile.put(Element.BEAST,  new double[]{1.2, 1.6, 0.9, 0.5, 0.8});
        profile.put(Element.LIGHT,  new double[]{1.0, 0.7, 1.2, 1.1, 1.0});
        profile.put(Element.DARK,   new double[]{1.0, 1.4, 0.7, 1.1, 0.8});
        // star elements (also 5.0 in total)
        profile.put(Element.METAL,   new double[]{1.0, 1.3, 1.4, 0.5, 0.8});
        profile.put(Element.THUNDER, new double[]{0.9, 1.4, 0.8, 1.2, 0.7});
        profile.put(Element.WIND,    new double[]{0.9, 1.0, 0.7, 1.4, 1.0});
        profile.put(Element.LUNAR,   new double[]{1.2, 0.7, 1.2, 0.9, 1.0});
        profile.put(Element.SOLAR,   new double[]{1.0, 1.3, 0.8, 1.3, 0.6});
        profile.put(Element.SPIRIT,  new double[]{0.9, 0.6, 1.0, 1.3, 1.2});
        profile.put(Element.GRAVITY, new double[]{1.3, 0.8, 1.3, 0.9, 0.7});
        profile.put(Element.VENOM,   new double[]{0.8, 1.2, 0.6, 1.4, 1.0});
        profile.put(Element.COMET,   new double[]{0.8, 1.5, 0.6, 1.3, 0.8});
        profile.put(Element.FROST,   new double[]{1.1, 0.8, 1.3, 0.7, 1.1});
        profile.put(Element.NEBULA,  new double[]{1.0, 0.7, 0.9, 1.5, 0.9});
        profile.put(Element.DREAM,   new double[]{1.1, 0.9, 0.8, 1.1, 1.1});
    }

    // base stats by star rank (index = stars)
    static final int[] HP_BASE   = {0, 50, 70, 88, 110, 132, 175};
    static final int[] STAT_BASE = {0,  9, 12, 16,  21,  29,  40};

    // stats = star base x average profile of the beast's elements
    // returns {hp, pAtk, pDef, mAtk, mDef}
    static int[] statsFor(int stars, Element... els) {
        double[] avg = new double[5];
        for (Element e : els) {
            double[] p = profile.get(e);
            for (int i = 0; i < 5; i++) avg[i] += p[i] / els.length;
        }
        int[] r = new int[5];
        r[0] = (int) Math.round(HP_BASE[stars] * avg[0]);
        for (int i = 1; i < 5; i++) r[i] = (int) Math.round(STAT_BASE[stars] * avg[i]);
        return r;
    }

    static Beast make(String name, int stars, Element... els) {
        int[] s = statsFor(stars, els);
        return new Beast(name, els, stars, s[0], s[1], s[2], s[3], s[4]);
    }
}
