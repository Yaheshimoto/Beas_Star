import java.io.*;
import java.util.*;

/**
 * Bag and wandering shop   (part 8 of 20)
 * Feature tags: [F19]
 * Where: main menu 10
 * This file extends StatsPanel, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
class BagShop extends StatsPanel {

    // ===== [F19] BAG & SHOP =====
    static Map<Item, Integer> bag = new EnumMap<Item, Integer>(Item.class);

    static int count(Item it) {
        Integer n = bag.get(it);
        return n == null ? 0 : n;
    }

    static void addItem(Item it, int n) {
        bag.put(it, count(it) + n);
    }

    static void takeItem(Item it) {
        bag.put(it, Math.max(0, count(it) - 1));
    }

    static Item randomItem(boolean hold) {
        List<Item> l = new ArrayList<Item>();
        for (Item it : Item.values()) if (it.hold == hold) l.add(it);
        return l.get(rng.nextInt(l.size()));
    }

    // a beast that is fused away gives its hold item back
    static void returnHeld(Beast b) {
        if (b.held == null) return;
        addItem(b.held, 1);
        System.out.println(b.held.label + " went back to the Bag.");
        b.held = null;
    }

    // fragments after a Fortune Charm bonus
    static int withFortune(Beast me, int reward) {
        return me.held == Item.FORTUNE_CHARM ? reward * (100 + FORTUNE_BONUS) / 100 : reward;
    }

    static void itemPanel(Item it) {
        header(it.label.toUpperCase());
        row(it.hold ? "Hold item (one per beast)" : "Consumable");
        row("  " + it.d1);
        if (it.d2.length() > 0) row("  " + it.d2);
        sep();
        row("Price  : " + it.price);
        row("You own: " + count(it));
        top();
    }

    // consumables used up when they work; returns true if the item was used
    static boolean useConsumable(Item it, Beast b, boolean inBattle) {
        switch (it) {
            case STAR_POTION:
            case NOVA_POTION: {
                if (b.hp >= b.maxHp) {
                    System.out.println(b.name + "'s HP is already full.");
                    return false;
                }
                int heal = it == Item.NOVA_POTION ? b.maxHp : b.maxHp * POTION_HEAL / 100;
                heal = Math.min(heal, b.maxHp - b.hp);
                b.hp += heal;
                System.out.println(b.name + " recovers " + heal + " HP!");
                return true;
            }
            case PURIFIER: {
                List<Status> bad = new ArrayList<Status>();
                for (Status st : b.fx.keySet()) if (st != Status.STURDY) bad.add(st);
                if (bad.isEmpty()) {
                    System.out.println(b.name + " has no negative status.");
                    return false;
                }
                for (Status st : bad) b.fx.remove(st);
                System.out.println(b.name + " is cleansed!");
                return true;
            }
            case POWER_TONIC:
                if (!inBattle) {
                    System.out.println("Use it in battle.");
                    return false;
                }
                if (b.boost > 0) {
                    System.out.println(b.name + " is already boosted.");
                    return false;
                }
                b.boost = TONIC_TURNS;
                System.out.println(b.name + " bristles with power! +" + TONIC_BONUS + "% damage.");
                return true;
            case PHOENIX_FEATHER:
                if (!inBattle) {
                    System.out.println("Use it in battle.");
                    return false;
                }
                if (b.feather) {
                    System.out.println(b.name + " already has a feather.");
                    return false;
                }
                b.feather = true;
                System.out.println("A Phoenix Feather glows around " + b.name + "!");
                return true;
            case STAR_CANDY:
                if (inBattle) {
                    System.out.println("Use it outside battle.");
                    return false;
                }
                if (b.level >= MAX_LEVEL) {
                    System.out.println(b.name + " is at max level.");
                    return false;
                }
                System.out.println(b.name + " eats the candy! +" + CANDY_EXP + " EXP");
                b.gainExp(CANDY_EXP);
                return true;
            default:
                return false;
        }
    }

    // owned items of one kind (hold items or consumables)
    static List<Item> ownedItems(boolean hold) {
        List<Item> l = new ArrayList<Item>();
        for (Item it : Item.values()) if (it.hold == hold && count(it) > 0) l.add(it);
        return l;
    }

    // numbered list of items; returns the pick, or null for back
    static Item pickItem(String heading, List<Item> opts) {
        header(heading);
        for (int i = 0; i < opts.size(); i++) {
            row((i + 1) + ") " + opts.get(i).label + " x" + count(opts.get(i)));
        }
        sep();
        row("0) Back");
        askInput();
        int n = readInt();
        if (n < 1 || n > opts.size()) return null;
        return opts.get(n - 1);
    }

    static void bagMenu() {
        while (true) {
            header("B A G");
            row("Fragments: " + fragments);
            sep();
            row("-- CONSUMABLES --");
            List<Item> cons = ownedItems(false);
            if (cons.isEmpty()) row("(none)");
            for (Item it : cons) row(it.label + " x" + count(it));
            row("-- HOLD ITEMS --");
            List<Item> holds = ownedItems(true);
            if (holds.isEmpty()) row("(none)");
            for (Item it : holds) row(it.label + " x" + count(it));
            row("-- HELD --");
            boolean any = false;
            for (Beast b : team) {
                if (b.held == null) continue;
                row(b.name + ": " + b.held.label);
                any = true;
            }
            if (!any) row("(none)");
            sep();
            row("1) Give hold item");
            row("2) Take back hold item");
            row("3) Use item");
            row("4) Item info");
            row("0) Back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n == 1) giveHold();
            else if (n == 2) takeBackHold();
            else if (n == 3) useFromBag();
            else if (n == 4) itemCatalog();
        }
    }

    static void giveHold() {
        List<Item> opts = ownedItems(true);
        if (opts.isEmpty()) {
            System.out.println("You have no hold items.");
            return;
        }
        Item it = pickItem("GIVE WHICH ITEM?", opts);
        if (it == null) return;
        Beast b = chooseBeast();
        if (b == null) return;
        if (b.held != null) addItem(b.held, 1); // swap: the old item goes back
        takeItem(it);
        b.held = it;
        b.recalc();
        b.hp = b.maxHp;
        System.out.println(b.name + " now holds " + it.label + ".");
    }

    static void takeBackHold() {
        Beast b = chooseBeast();
        if (b == null) return;
        if (b.held == null) {
            System.out.println(b.name + " holds nothing.");
            return;
        }
        addItem(b.held, 1);
        System.out.println(b.name + " gives back " + b.held.label + ".");
        b.held = null;
        b.recalc();
        b.hp = b.maxHp;
    }

    static void useFromBag() {
        List<Item> opts = ownedItems(false);
        if (opts.isEmpty()) {
            System.out.println("You have no consumables.");
            return;
        }
        Item it = pickItem("USE WHICH ITEM?", opts);
        if (it == null) return;
        Beast b = chooseBeast();
        if (b == null) return;
        if (useConsumable(it, b, false)) takeItem(it);
    }

    // every item in the game with its description
    static void itemCatalog() {
        Item[] all = Item.values();
        while (true) {
            header("ITEM INFO");
            for (int i = 0; i < all.length; i++) {
                row(pad((i + 1) + ")", 4) + all[i].label + (all[i].hold ? " (hold)" : ""));
            }
            sep();
            row("Number = details, 0 = back");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n >= 1 && n <= all.length) itemPanel(all[n - 1]);
        }
    }

    // battle bag: pick a consumable; returns true if one was used (it costs the turn)
    static boolean battleBag(Beast me) {
        List<Item> opts = new ArrayList<Item>();
        for (Item it : ownedItems(false)) {
            if (it != Item.STAR_CANDY) opts.add(it);
        }
        if (opts.isEmpty()) {
            System.out.println("You have no battle items.");
            return false;
        }
        Item it = pickItem("BATTLE BAG", opts);
        if (it == null || !useConsumable(it, me, true)) return false;
        takeItem(it);
        return true;
    }

    // the road to a constellation: sometimes a wandering shop appears
    static void venture(Constellation c) {
        System.out.println();
        tell("You venture into the wild toward " + c.name + "...");
        pause(600);
        if (rng.nextInt(100) >= SHOP_CHANCE) {
            tell("The road is quiet. Only wind and starlight.");
            return;
        }
        tell("A wandering star merchant waves you over!");
        shop();
    }

    // random stock: a few consumables and hold items, each hold item only once
    static void shop() {
        List<Item> cons = new ArrayList<Item>(), holds = new ArrayList<Item>();
        for (Item it : Item.values()) (it.hold ? holds : cons).add(it);
        Collections.shuffle(cons, rng);
        Collections.shuffle(holds, rng);
        List<Item> stock = new ArrayList<Item>();
        List<Integer> left = new ArrayList<Integer>();
        for (int i = 0; i < SHOP_CONSUMABLES; i++) { stock.add(cons.get(i)); left.add(3); }
        for (int i = 0; i < SHOP_HOLDS; i++) { stock.add(holds.get(i)); left.add(1); }

        while (true) {
            header("WANDERING SHOP");
            row("Fragments: " + fragments);
            sep();
            for (int i = 0; i < stock.size(); i++) {
                Item it = stock.get(i);
                row((i + 1) + ") " + pad(it.label, 16) + (left.get(i) > 0 ? "" + it.price : "SOLD"));
            }
            sep();
            row((stock.size() + 1) + ") Open bag");
            row("0) Leave");
            askInput();
            int n = readInt();
            if (n == 0) return;
            if (n == stock.size() + 1) {
                bagMenu();
                continue;
            }
            if (n < 1 || n > stock.size()) continue;
            Item it = stock.get(n - 1);
            if (left.get(n - 1) == 0) {
                System.out.println("Sold out!");
                continue;
            }
            itemPanel(it);
            System.out.print("Buy for " + it.price + "? (y/n) > ");
            if (!in.nextLine().trim().equalsIgnoreCase("y")) continue;
            if (fragments < it.price) {
                System.out.println("Not enough fragments!");
                continue;
            }
            fragments -= it.price;
            addItem(it, 1);
            left.set(n - 1, left.get(n - 1) - 1);
            System.out.println("Bought " + it.label + "!");
        }
    }
}
