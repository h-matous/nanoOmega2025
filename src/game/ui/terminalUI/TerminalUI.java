package game.ui.terminalUI;

import game.farm.Crop;
import game.market.Market;
import game.player.Player;
import game.ui.UI;
import game.ui.font;

import java.util.InputMismatchException;
import java.util.Random;
import java.util.Scanner;


/**
 * Třída game.ui.terminalUI.TerminalUI "uživatelské rozhraní v konzoli" slouží k správě interakce programu a hráče, implementuje rozhraní game.ui.UI "uživatelské rozhraní"
 */
public class TerminalUI implements UI {
    private final Scanner scn;

    private int lastUIntScan;
    private String lastFaultyUIntScan;
    private String lastStringScan;

    private static Random rand;

    /**
     * Bezparametrický konstruktor slouží k inicializaci scanneru, generátoru náhodných čísel a k nastavení posledních načtených hodnot na jejich výchozí hodnoty
     */
    public TerminalUI() {
        scn = new Scanner(System.in);

        resetLastUInt();
        resetLastFaultyUInt();
        resetLastString();

        rand = new Random();
    }

    //Výpis
    @Override
    public void print(String str) {
        System.out.print(str);
    }

    @Override
    public void println(String str) {
        print(str + "\n");
    }

    //Uvítání
    @Override
    public String introduction() {
        println("\n" + font.green() + "Farming simulator " + font.yellow() + "1990" + font.reset());
        print("\n");
        println(font.bold() + font.blue() + "Matouš Hruška, C1b" + font.reset());
        print("\n\n");

        //Nastavení jména hráče
        println(font.bold() + "Zadejte jméno Vašeho farmáře:" + font.reset());
        scanNextLine();

        print("\n");


        //Ošetření jména uživatele
        while (getLastString().contains(":") || getLastString().contains(",") || getLastString().isBlank()) {
            println(font.red() + "Vaše jméno nesmí obsahovat \":\" nebo \",\" a nesmí být prázdné!" + font.reset());
            println(font.bold() + "Znovu prosím zadejte jméno Vašeho farmáře:" + font.reset());

            scanNextLine();

            print("\n");
        }

        return getLastString();
    }


    //Vypíše statistiky orné půdy "pozemku" a jeho číslo pořadí ze všech pozemků vlastněných hráčem
    @Override
    public void showFarmlandStats(Player player, int index) {
        println(font.magenta() + "Pozemek " + font.underline() + index + font.reset() + ", plodina: " + font.bold() + player.getFarmlands().get(index).getCurrentCrop().getName() + font.reset() + ", zbývající počet kol do dozrání plodiny: " + player.getFarmlands().get(index).timeLeftUntilGrowth());
    }

    @Override
    public void showRoundStats(Player player, Market market, int round, int amountOfRounds) {
        print("\n");
        println(font.italic() + font.pink() + "Kolo: " + round + font.reset() + "\n");

        println("Máte " + font.cyan() + player.getAmountOfMoney() + " Kč" + font.reset() + " a vlastníte " + font.magenta() + player.getFarmlands().size() + font.reset() + " zemědělských pozemků...\n");

        for (int i = 0; i < player.getFarmlands().size(); i++) {
            showFarmlandStats(player, i);
        }

        println("\n");


        //Výpis možných akcí

        print(font.bold() + "Zadejte jednu z těchto akcí:" + font.reset() + " ");

        //Zobrazíme "zasadit" červeně pokud, není žádné pole volné nebo pokud hráč nemá peníze na nové semena plodiny
        if (!player.isAnyFarmlandEmpty() || player.getAmountOfMoney() < market.getLowestCropSeedPrice()) print(font.red() + "zasadit" + font.reset());
        else print(font.green() + "zasadit" + font.reset());

        print(", ");

        //Zobrazíme "sklidit" červeně, není žádné pole pole které lze sklidit
        if (!player.isAnyFarmlandHarvestable()) print(font.red() + "sklidit" + font.reset());
        else print(font.green() + "sklidit" + font.reset());

        print(", ");

        //Zobrazíme "inventář" modře, pokud nemá hráč žádnou sklizeň v inventáři, protože se může dívat do inventáře i kdyby ho měl prázdný
        if (player.getHarvestInventory().isInventoryEmpty()) print(font.blue() + "inventář" + font.reset());
        else print(font.green() + "inventář" + font.reset());

        print(", ");

        //Zobrazíme "trh" modře
        print(font.blue() + "trh" + font.reset());

        print(", ");

        //Zobrazíme "prodat" červeně, pokud hráč nemá co prodávat
        if (player.getHarvestInventory().isInventoryEmpty()) print(font.red() + "prodat" + font.reset());
        else print(font.green() + "prodat" + font.reset());

        print(", ");

        //Zobrazíme "konec" oranžově, pokud ještě není na posledním kole, jinak zobrazíme tyrkysově
        if (amountOfRounds - round > 0) print(font.orange() + "konec" + font.reset());
        else print(font.rgb(0, 250, 200) + "konec" + font.reset());

        print(", ");

        //Zobrazíme "help" tmavě modře
        print(font.bold() + font.rgb(25, 70, 255) + "help" + font.reset());

        print("\n");
    }


    @Override
    public String getActionChoice() {
        //Načtení volby hráče
        scanNextLine();

        print("\n");

        return UI.toLowercaseAscii(getLastString());
    }


    @Override
    public void showMarket(Player player, Market market) {
        print("\n");

        //Prvně se najde písmenově nejdelší cena / název plodiny a poté se uloží do proměnné
        int totalAmountOfChars = 0;

        //Bude iterovat pro 3x pro tyto hodnoty protože, vyhledáváme nejdelší cenu / název z 3 různých řádků (název plodiny, cena semen plodiny, prodejní cena sklizně)
        for (int i = 0; i < market.getCrops().size(); i++) {
            if (Crop.getPrettyCropName(market, i).length() > totalAmountOfChars) totalAmountOfChars = Crop.getPrettyCropName(market, i).length();
            if (Crop.getPrettySeedPrice(player, market, i).length() > totalAmountOfChars) totalAmountOfChars = Crop.getPrettySeedPrice(player, market, i).length();
            if (Crop.getPrettySellingPrice(player, market, i).length() > totalAmountOfChars) totalAmountOfChars = Crop.getPrettySellingPrice(player, market, i).length();
        }

        //Přidáme nějaký offset, aby u sebe nebyly názvy / ceny namačkané
        totalAmountOfChars = totalAmountOfChars + 10; //Min. doporučený offset je 10 (případně až 5)


        //Výpis názvů plodin
        for (int i = 0; i < market.getCrops().size(); i++) {
            String string = Crop.getPrettyCropName(market, i);

            while (string.length() < totalAmountOfChars) string = string + " ";

            print(string);
        }

        //Ceny semen plodin
        print("\n\nCeny semen plodin:\n");

        for (int i = 0; i < market.getCrops().size(); i++) {
            String string = Crop.getPrettySeedPrice(player, market, i);

            while (string.length() < totalAmountOfChars + 1) string = string + " ";

            print(string);
        }


        //Přibližný výdělek z prodeje sklizně plodin
        print("\n\nPřibližný výdělek z prodeje sklizně plodin:\n");

        for (int i = 0; i < market.getCrops().size(); i++) {
            String string = Crop.getPrettySellingPrice(player, market, i);

            while (string.length() < totalAmountOfChars + 1) string = string + " ";

            print(string);
        }

        print("\n");
    }



    //Vrátí -1 pokud se nepovede načíst nezáporné číslo
    @Override
    public int scanNextUInt() {
        int number;

        try {
            number = scn.nextInt();
        }
        catch (InputMismatchException e) {
            //println("\nNebylo zadáno číslo...\n");

            number = -1;

            //Nastaví se poslední chybný UInt scan na načtený string
            lastFaultyUIntScan = scn.nextLine();
        }


        //Jestli je číslo, které uživatel zadal záporné, vrátíme -1
        if (number < 0) number = -1;

        lastUIntScan = number;

        return lastUIntScan;
    }

    @Override
    public void scanNextLine() {
        lastStringScan = scn.nextLine();
    }


    @Override
    public void stall() {
        scn.nextLine();
    }


    //Random
    @Override
    public Random getRnd() {
        return rand;
    }


    //Resety
    @Override
    public void resetLastUInt() {
        lastUIntScan = -1;
    }
    @Override
    public void resetLastFaultyUInt() {
        lastFaultyUIntScan = "";
    }
    @Override
    public void resetLastString() {
        lastStringScan = "";
    }


    //Gettery
    @Override
    public int getLastUInt() {
        return lastUIntScan;
    }
    @Override
    public String getLastFaultyUInt() {
        return lastFaultyUIntScan;
    }
    @Override
    public String getLastString() {
        return lastStringScan;
    }
}