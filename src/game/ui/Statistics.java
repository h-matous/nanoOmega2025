package game.ui;

import game.market.Market;
import game.player.Player;

import java.io.*;
import java.util.ArrayList;



/**
 * Třída game.ui.Statistics "statistiky" slouží k zpracování a čtení statistik ze souboru
 */
public class Statistics {

    //Metody pro zpracování statistik

    /**
     * Slouží k získání zpracovaného řetězce (String), který obsahuje statistiku hráče k zápisu do souboru
     * @param player aktuální hráč
     * @param market aktuální trh
     * @param endingRound číslo kola na kterém hráč skončil
     * @return vrací řetězec statistiky k zápisu
     */
    private static String getPlayerStatistic(Player player, Market market, int endingRound) {
        return player.getName() + ": " + "Celkový výdělek" + ": " + player.getTotalEarnings() + ", " + "Počet kol" + ": " + endingRound + ", " + "Počet zasazených plodin" + ": " + player.getAmountOfPlantedCrops() + ", " + "Počet sklizených plodin" + ": " + player.getAmountOfHarvestedCrops() + ", " + "Nejvýnosnější plodina" + ": " + market.getMostEarningCrop().getName() + ", " + "Datum a čas" + ": " + UI.getDateTime();
    }

    /**
     * Slouží k získání celkového výdělku ze statistiky hráče
     * @param str vstupní statistika hráče
     * @return vrací výdělek hráče ze statistiky (int)
     */
    private static int getTotalEarningFromStat(String str) {
        //Celkový výdělek je na 3. pozici pokud rozdělíme (už jednou rozdělený řádek regexem ", ") řádek pomocí regex ": ", ale pole začíná od 0, takže v poli je to 2. pozice
        return Integer.parseInt(str.split(", ")[0].split(": ")[2]);
    }


    /**
     * Slouží k zápisu statistiky do souboru
     * @param ui aktuální používané uživatelské rozhraní
     * @param statistic statistika, která se má zapsat do souboru
     * @param fileName cesta a název souboru do kterého se má statistika zapsat
     * @param append zdali se má aktuální soubor přepsat nebo se má statistika zapsat na konec souboru
     */
    private static void writeStatToFile(UI ui, String statistic, String fileName, boolean append) {
        boolean shouldTryToWrite = true;

        while (shouldTryToWrite) {
            try {
                FileWriter fw = new FileWriter(fileName, append);
                BufferedWriter bw = new BufferedWriter(fw);

                bw.write(statistic);
                bw.newLine();

                bw.close();

                shouldTryToWrite = false;

            } catch (IOException e) {

                ui.println("\n" + font.bold() + font.red() + "Nepovedlo se zapsat statistiky do souboru! (je pravděpodobné, že soubor " + fileName + " zrovna používá jiný program)" + font.reset());

                ui.println("\n" + font.bold() + font.blue() + "Přejete si zkusit zapsat statistiky do souboru znovu? (odpovězte \"ano\", pokud chcete zkusit znovu)" + font.reset());
                ui.scanNextLine();

                //Jestli si uživatel přeje soubor se statistikami přepsat, přepíšeme ho
                if (!UI.toLowercaseAscii(ui.getLastString()).equals("ano")) {
                    shouldTryToWrite = false;
                }

                ui.resetLastString();
            }
        }

    }

    /**
     * Slouží k celkovému řešení statistik hry
     * @param ui aktuální používané uživatelské rozhraní
     * @param player aktuální hráč
     * @param market aktuální trh
     * @param endingRound číslo kola na kterém hráč skončil
     */
    public static void handleStatistics(UI ui, Player player, Market market, int endingRound) {

        String statisticFileName = "statistiky.txt";

        FileReader fr;

        //ArrayList všech řádku se všemi rekordmi
        ArrayList<String> prevRecordsLines;

        try {
            fr = new FileReader(statisticFileName);
            BufferedReader br = new BufferedReader(fr);

            //Index řádku v souboru se statistikami hráče s největším výdělkem
            int biggestEarninglineIndex = 0;

            prevRecordsLines = new ArrayList<>();

            String str = br.readLine();

            int loopIteration = 0;
            while (str != null) {

                prevRecordsLines.add(str);

                //Postupně najde index řádku hráče s největším výdělkem v souboru "statistiky.txt"
                if (getTotalEarningFromStat(str) > getTotalEarningFromStat(prevRecordsLines.get(biggestEarninglineIndex))) {
                    biggestEarninglineIndex = loopIteration;
                }

                //Další řádek v souboru a další iterace smyčky
                str = br.readLine();
                loopIteration++;
            }

            //Nový poslední řádek
            prevRecordsLines.add(getPlayerStatistic(player, market, endingRound)); //Current game.player


            //Jestli má aktuální hráč větší výdělek než, rekord hráče s předchozím největším výdělkem, tak vypíšeme, že aktuální hráč překonal předchozí rekord
            if (getTotalEarningFromStat(prevRecordsLines.get(biggestEarninglineIndex)) < player.getTotalEarnings()) {

                ui.println(font.orange() + "Překonali jste všechny předchozí rekordy!" + font.reset());
                ui.println("\nPředchozí největší rekord: " + prevRecordsLines.get(biggestEarninglineIndex) + "\n");
                ui.println(font.pink() + "Váš rekord: " + prevRecordsLines.getLast() + font.reset());

            }
            else {

                ui.println(font.bold() + "Největší stávající rekord: " + prevRecordsLines.get(biggestEarninglineIndex) + font.reset() + "\n");
                ui.println(font.pink() + "Vaše nejaktuálnější statistika: " + prevRecordsLines.getLast() + font.reset());
            }

            //Zápis nové statistiky
            writeStatToFile(ui, prevRecordsLines.getLast(), statisticFileName, true);
        }

        catch (FileNotFoundException e) {
            //Jestli soubor neexistuje, vytvoří se a napíšou se do něj statistiky
            //Jestli se nepovede Integer.parseInt nebo jestli je špatně odděleny jednotlivé statistiky kvůli např. uživatelem upravený soubor "statistiky.txt", tak soubor přepíšeme
            ui.println("\nNeexistují žádné předchozí statistiky...\n");
            ui.println(font.pink() + "\nVaše aktuální statistika: " + getPlayerStatistic(player, market, endingRound));

            writeStatToFile(ui, getPlayerStatistic(player, market, endingRound), statisticFileName, false);
        }
        //Soubor se statistikami je poškozený (je možné, že ho vytvořil uživatel nebo jiný program a je určen k jinému účelu)
        catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {

            System.out.println(e.getMessage());

            ui.resetLastString();

            while (!UI.toLowercaseAscii(ui.getLastString()).equals("ne")) {
                ui.println(font.bold() + font.red() + "Soubor se statistikami je poškozený nebo už byl využit k jinému účelu!" + font.reset());
                ui.println("\n" + font.bold() + font.blue() + "Chcete Váš soubor \"" + statisticFileName + "\" přepsat na nový soubor? (odpovězte \"ano\", pokud ho chcete přepsat)" + font.reset());
                ui.scanNextLine();

                //Jestli si uživatel přeje soubor se statistikami přepsat, přepíšeme ho
                if (UI.toLowercaseAscii(ui.getLastString()).equals("ano")) {
                    ui.println("\nZnovu se vytváří nový soubor...");
                    ui.print("\n\n");
                    ui.println(font.pink() + "Vaše aktuální statistika: " + getPlayerStatistic(player, market, endingRound));

                    writeStatToFile(ui, getPlayerStatistic(player, market, endingRound), statisticFileName, false);
                }
            }

        }
        catch (IOException e) {
            ui.println("\n" + font.bold() + font.red() + "Nepovedlo se přečíst soubor \"" + statisticFileName + "\"!");
        }

    }
}