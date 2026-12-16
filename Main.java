/*
 * ========================== BEAST STAR : FILE MAP ==========================
 * Put all .java files in ONE folder and run Main.java.
 * Each file extends the one before it (Core is the base, Main is the top),
 * so every file can call the methods and use the data of the files above it.
 *
 *  #   FILE          TAGS            FEATURE                     MENU
 *  1   Core          F00             UI and text helpers         -
 *  2   Elements      F01             Elements and type chart     -
 *  3   Powers        F03-F06         Passives, element powers    -
 *  4   Effects       F07, F08        Status effects, items       -
 *  5   Beasts        F09, F02        Beast class, stat profiles  -
 *  6   GameData      F10             Beast lists, costs, limits  -
 *  7   StatsPanel    F18             Stats panel, My Beasts      3
 *  8   BagShop       F19             Bag and wandering shop      10
 *  9   Battle        F24             Battle                      1
 * 10   Ending        F22             Cosmic Door, the Creator    12
 * 11   Puzzles       F23             The 12 puzzles              -
 * 12   Adventure     F20             Star Adventure              8
 * 13   Badges        F21             Star Badges                 9
 * 14   BeastGuide    F13             Beast guide                 7
 * 15   StatusGuide   F14             Status guide                4
 * 16   Crater        F15             Crater (storage)            5
 * 17   Fuse          F16             Fuse                        6
 * 18   Wish          F17             Wish (gacha)                2
 * 19   Autosave      F12             Save / load                 -
 * 20   Main          F11             Main loop, main menu        11 quit
 *
 *  WHERE TO TUNE THE GAME
 *   wish prices, roster and crater size ..... GameData
 *   element powers and passives ............. Powers
 *   item effects, shop prices ............... Effects, BagShop
 *   guardian strength, badge rewards ........ GameData (adventure data)
 *   Creator (final boss) difficulty ......... Ending: CREATOR_HP, CREATOR_ATK
 *   save file ............................... Autosave: beaststar.sav
 * ===========================================================================
 */
import java.io.*;
import java.util.*;

/**
 * Main loop and main menu   (part 20 of 20)
 * Feature tags: [F11]
 * Where: run this one
 * This file extends Autosave, so it can use everything defined in the files above it
 * (see FILE MAP in Main.java).
 */
public class Main extends Autosave {

    // ===== [F11] MAIN LOOP =====
    public static void main(String[] args) {
        initBeasts();
        initZodiac();

        System.out.println();
        top();
        title("B E A S T   S T A R");
        top();
        if (loadGame()) {
            System.out.println("Save loaded. Welcome back!");
        } else {
            System.out.println("Your free Classic Box!");
            openBox();
            saveGame();
        }

        while (true) {
            mainMenu();
            String c = in.nextLine().trim();
            if (c.equals("1")) battle();
            else if (c.equals("2")) wishMenu();
            else if (c.equals("3")) myBeasts();
            else if (c.equals("4")) statusGuide();
            else if (c.equals("5")) craterMenu();
            else if (c.equals("6")) fuseMenu();
            else if (c.equals("7")) beastGuide();
            else if (c.equals("8")) adventureMenu();
            else if (c.equals("9")) badgeMenu();
            else if (c.equals("10")) bagMenu();
            else if (c.equals("12") && badgeCount() == zodiac.size()) cosmicDoor();
            else if (c.equals("11")) {
                saveGame();
                System.out.println("Game saved. Bye, Beast Master!");
                break;
            }
            saveGame(); // autosave after every menu action
        }
    }

    static void mainMenu() {
        header("B E A S T   S T A R");
        row("Fragments: " + fragments);
        row("Roster   : " + team.size() + "/" + TEAM_LIMIT);
        row("Crater   : " + crater.size() + "/" + CRATER_LIMIT);
        sep();
        row("1) Battle Beast Master");
        row("2) Wish");
        row("3) My Beasts / Stats");
        row("4) Status Guide");
        row("5) Crater");
        row("6) Fuse");
        row("7) Beast Guide");
        row("8) Star Adventure");
        row("9) Star Badges (" + badgeCount() + "/" + zodiac.size() + ")");
        row("10) Bag");
        row("11) Quit");
        if (badgeCount() == zodiac.size()) row("12) ** Cosmic Door **");
        askInput();
    }
}
