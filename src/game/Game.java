package game;

import game.market.Market;
import game.player.*;
import game.player.playerActions.*;
import game.ui.*;
import game.ui.terminalUI.TerminalUI;


/**
 * Třída game.Game "hra" slouží k správě průběhu celé hry a uchovává aktuální kolo, uživatelské rozhraní, trh a hráče
 */
public class Game {
    private Market market;
    private Player player;

    /**
     * Metoda určuje jestli hra může skončit předčasně, nastane jestliže hráč nebude mít dostatek peněz na jakékoliv další semena a zároveň nemá vysetou žádnou plodinu a zároveň nemá co prodávat
     * @return Boolean, který určuje jestli může skončit předčasně
     */
    private boolean canCancelEarly() {
        return player.areAllFarmlandsEmpty() && (player.getAmountOfMoney() < market.getLowestCropSeedPrice() && player.getHarvestInventory().isInventoryEmpty());
    }


    /**
     * Metoda slouží k zahájení hry a gameloopu
     */
    public void play() {

        int round = 0; //Počítání kola (1 kolo = ~20 reálných dní)

        UI ui = new TerminalUI();

        market = new Market();

        int amountOfRounds = 100; //Hra bude dlouhá 100 kol
        int initialPlayerBudget = 100000 + ui.getRnd().nextInt(-50000, 50000 + 1); //Hráč může získat počáteční rozpočet od 50000 Kč do 150000 Kč



        //Úvod
        String playerName = ui.introduction();


        //Inicializace hráče, nastavení jeho jména, počátečního rozpočtu a počtu orných půd (pozemků)
        player = new Player(playerName, initialPlayerBudget, 5, market);



        //Gameloop bude iterovat dokud nebude kolo 100 nebo dokud nebude moci skončit předčasně
        while (round < amountOfRounds && !canCancelEarly()) { //1 herní kolo = ~20 dní

            //Přidání dalšího kola
            round++;

            //Reset posledních načtených hodnot
            ui.resetLastUInt();
            ui.resetLastFaultyUInt();//
            ui.resetLastString();


            //Kolo skončí až hráč napíše "konec"
            while (!UI.toLowercaseAscii(ui.getLastString()).equals("konec")) {

                //Výpis farmy hráče
                ui.showRoundStats(player, market, round, amountOfRounds);

                //Výběr akce hráče
                switch (ui.getActionChoice()) {
                    //Řešení akce "zasadit"

                    case "zasadit": {
                        FarmActions.zasadit(player, ui, market);
                        break;
                    }

                    //Řešení akce "sklidit"

                    case "sklidit": {
                        FarmActions.sklidit(player, ui, market);
                        break;
                    }

                    //Řešení akce "inventář"

                    case "inventar": {
                        MenuActions.inventar(player, ui, market);
                        break;
                    }

                    //Řešení akce "trh"

                    case "trh": {
                        MenuActions.trh(player, ui, market);
                        break;
                    }

                    //Řešení akce "prodat"

                    case "prodat": {
                        FarmActions.prodat(player, ui, market);
                        break;
                    }

                    //Řešení akce "konec"

                    case "konec": {
                        round = MenuActions.konec(player, ui, market, round, amountOfRounds);
                        break;
                    }


                    //Řešení akce "help"

                    case "help": {
                        MenuActions.help(ui);
                        break;
                    }

                    //Akce neexistuje
                    default: {
                        ui.println(font.red() + "Vybraná akce neexistuje..." + font.reset());
                        ui.stall();
                    }
                }

            }
        }

        //Zpracování statistik na konci hry
        Statistics.handleStatistics(ui, player, market, round);
    }

}