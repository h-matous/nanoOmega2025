package game.player.playerActions;

import game.farm.Crop;
import game.market.Market;
import game.player.Player;
import game.ui.UI;
import game.ui.font;

import java.util.ArrayList;

/**
 * Třída game.player.playerActions.FarmActions "akce uživatele, které souvisí s farmou hřáče" slouží k exekuci kódu akce, kterou si vybral hráč
 */
public class FarmActions {
    /**
     * Slouží k řešení akce "zasadit" vyvolanou hráčem, hráče se zeptá kam chce plodinu zasadit, poté jakou plodinu chce zasadit
     * @param player aktuální hráč
     * @param ui aktuální používané uživatelské rozhraní
     * @param market aktuální trh
     */
    public static void zasadit(Player player, UI ui, Market market) {
        //Jestli je alespoň jedno pole (pozemek) volné a zároveň jestli má hráč dostatek peněz alespoň na nejlevnější semena
        if (player.isAnyFarmlandEmpty() && player.getAmountOfMoney() >= market.getLowestCropSeedPrice()) {

            ArrayList<Integer> emptyFarmlandIndexes = new ArrayList<>();

            for (int i = 0; i < player.getFarmlands().size(); i++) {
                //Jestli je orná půda bez plodiny
                if (player.getFarmlands().get(i).getCurrentCrop().isNoCrop()) {
                    emptyFarmlandIndexes.add(i);
                    ui.showFarmlandStats(player, i);
                }
            }
            ui.print("\n");

            ui.println(font.bold() + "Zadejte číslo pozemku" + font.reset() + ", do kterého chcete zasadit plodinu " + font.lightBlue() + "(můžete naspat " + font.bold() + "\"všude\"" + font.reset() + font.lightBlue() + ", pro zasazení plodiny do co nejvíce pozemků)" + font.reset() + ":");

            //Resety
            ui.resetLastString();
            ui.resetLastUInt();
            ui.resetLastFaultyUInt();

            int chosenFarmlandIndex = ui.scanNextUInt();

            ui.print("\n");

            //Jestli vybraný pozemek existuje nebo jestli se hráč rozhodl zasadit plodinu "všude" kam může
            if ((!(chosenFarmlandIndex > player.getFarmlands().size() - 1) && !(chosenFarmlandIndex < 0)) || UI.toLowercaseAscii(ui.getLastFaultyUInt()).equals("vsude")) {

                ui.resetLastUInt();

                //Jestli je vybraný jeden z pozemků, na který lze zasadit novou plodinu (jestli je vybraná orná půda aktuálně bez plodiny) nebo pokud uživatel nezadal UInt, tak jestli řetězec, který zadal byl "vsude"
                if (emptyFarmlandIndexes.contains(chosenFarmlandIndex) || UI.toLowercaseAscii(ui.getLastFaultyUInt()).equals("vsude")) {

                    ui.showMarket(player, market);

                    if (UI.toLowercaseAscii(ui.getLastFaultyUInt()).equals("vsude")) {
                        ui.println("\n" + font.bold() + "Zadejte název plodiny" + font.reset() + ", kterou chcete zasadit do " + font.magenta() + "všech možných pozemků" + font.reset() + ":");
                    }
                    else {
                        ui.println("\n" + font.bold() + "Zadejte název plodiny" + font.reset() + ", kterou chcete zasadit do " + font.magenta() + "pozemku " + chosenFarmlandIndex + font.reset() + ":");
                    }

                    //Jestli byl zadán řetězec, ale jiný než "všude", musíme vyhodit poslední hodnotu ze scanneru
                    if (!UI.toLowercaseAscii(ui.getLastFaultyUInt()).equals("vsude") && ui.getLastUInt() < 0) {
                        ui.stall();
                    }

                    ui.scanNextLine();

                    ui.print("\n");

                    Crop chosenCrop = market.getMarketCrop(ui.getLastString());
                    ui.resetLastString();

                    if (chosenCrop.getName().equals(Crop.getNoCropInstance().getName())) {
                        ui.println(font.red() + "Vybraná plodina neexistuje..." + font.reset());
                        ui.stall();
                    }
                    else if (chosenCrop.getSeedPrice() > player.getAmountOfMoney()) {
                        ui.println(font.red() + "Nemáte dostatek peněz na semena vybrané plodiny..." + font.reset());
                        ui.stall();
                    }
                    else {
                        //Povedlo se zasadit plodinu na pole (pozemek)
                        if (UI.toLowercaseAscii(ui.getLastFaultyUInt()).equals("vsude")) {
                            //Reset
                            ui.resetLastFaultyUInt();

                            for (int i = 0; i < emptyFarmlandIndexes.size(); i++) {
                                player.plantToFarmland(ui, chosenCrop, emptyFarmlandIndexes.get(i), player, market);
                            }
                        }
                        else {
                            player.plantToFarmland(ui, chosenCrop, chosenFarmlandIndex, player, market);
                        }
                    }
                }
                else {
                    ui.println(font.red() + "Vybraný pozemek už obsahuje jinou plodinu..." + font.reset());
                    ui.stall();
                }
            }
            else {
                ui.println(font.red() + "Vybraný pozemek neexistuje..." + font.reset());
                ui.stall();
            }
        }
        else if (!player.isAnyFarmlandEmpty()) {
            ui.println(font.red() + "Nemáte žádnou ornou půdu k zasazení plodiny..." + font.reset());
            ui.stall();
        }
        else {
            ui.println(font.red() + "Nemáte dostatek peněz na žádné semena plodin..." + font.reset());
            ui.stall();
        }
    }

    /**
     * Slouží k řešení akce "sklidit" vyvolanou hráčem, hráče se zeptá jaký pozemek chce sklidit
     * @param player aktuální hráč
     * @param ui aktuální používané uživatelské rozhraní
     * @param market aktuální trh
     */
    public static void sklidit(Player player, UI ui, Market market) {
        //Jestli je alespoň jedno pole (pozemek) připraven ke sklizni
        if (player.isAnyFarmlandHarvestable()) {

            ArrayList<Integer> harvestableFarmlandIndexes = new ArrayList<>();

            for (int i = 0; i < player.getFarmlands().size(); i++) {
                //Jestli je možné plodinu na poli sklidit
                if (player.getFarmlands().get(i).isHarvestable()) {
                    harvestableFarmlandIndexes.add(i);
                    ui.showFarmlandStats(player, i);
                }
            }
            ui.print("\n");

            ui.println(font.bold() + "Zadejte číslo pozemku" + font.reset() + ", z kterého chcete sklidit plodinu " + font.lightBlue() + "(můžete naspat " + font.bold() + "\"vše\"" + font.reset() + font.lightBlue() + ", pro sklizení všech pozemků)" + font.reset() + ":");
            ui.scanNextUInt();

            ui.print("\n");


            int chosenFarmlandIndex = ui.getLastUInt();

            //Jestli vybraný pozemek existuje
            if (!(chosenFarmlandIndex < 0) && !(chosenFarmlandIndex > player.getFarmlands().size() - 1)) {

                //Jestli se dá sklidit plodina na vybraném pozemku
                if (harvestableFarmlandIndexes.contains(chosenFarmlandIndex)) {
                    player.harvestFarmland(chosenFarmlandIndex, market);
                }

                //Jinak jestli vybraný pozemek neobsahuje plodinu
                else if (player.getFarmlands().get(chosenFarmlandIndex).getCurrentCrop().isNoCrop()) {
                    ui.println(font.red() + "Na vybraném pozemku není žádná plodina..." + font.reset());
                    ui.stall();
                }
                //Jinak není plodina na vybraném pozemku dozrálá
                else {
                    ui.println(font.red() + "Na vybraném pozemku není plodina " + font.bold() + player.getFarmlands().get(chosenFarmlandIndex).getCurrentCrop().getName() + font.reset() + font.red() + " aktuálně zralá..." + font.reset());
                    ui.stall();
                }

            }
            else {
                //Jestli napsal "vše", tak sklidíme všechny možné orné pozemky
                if (UI.toLowercaseAscii(ui.getLastFaultyUInt()).equals("vse")) {

                    for (int i = 0; i < harvestableFarmlandIndexes.size(); i++) {
                        player.harvestFarmland(harvestableFarmlandIndexes.get(i), market);
                    }
                }
                else {
                    ui.println(font.red() + "Vybraný pozemek neexistuje..." + font.reset());
                    ui.stall();
                }

                ui.resetLastFaultyUInt();
            }

            //Jestli bylo zadáno číslo pozemku, které existuje, musíme vyhodit poslední hodnotu ze scanneru
            if (!(chosenFarmlandIndex < 0) && !(chosenFarmlandIndex > player.getFarmlands().size() - 1)) {
                ui.stall();
            }

        }
        else {
            ui.println(font.red() + "Nevlastníte žádný pozemek, na kterém lze aktuálně sklidit plodinu..." + font.reset());
            ui.stall();
        }
    }

    /**
     * Slouží k řešení akce "prodat" vyvolanou hráčem, hráče se zeptá kterou sklizeň chce prodat, poté kolik ji chce prodat
     * @param player aktuální hráč
     * @param ui aktuální používané uživatelské rozhraní
     * @param market aktuální trh
     */
    public static void prodat(Player player, UI ui, Market market) {
        //Jestli není inventář prázdný
        if (!player.getHarvestInventory().isInventoryEmpty()) {

            ArrayList<Integer> sellableHarvestIndexes = new ArrayList<>();


            for (int i = 0; i < player.getHarvestInventory().getHarvestInventories().size(); i++) {
                //Jestli má sklizně plodiny v inventáři více než 0 na pozici "i"
                if (player.getHarvestInventory().isAnyInventoryOfCropAtIndex(i)) {
                    sellableHarvestIndexes.add(i);
                }
            }

            //Výpis všech možných sklizní plodin, které může hráč prodat (má alespoň 1 sklizeň dané plodiny)
            player.getHarvestInventory().printPlayerInventory(ui, market, false);

            ui.print("\n\n");

            ui.println(font.bold() + "Zadejte název plodiny" + font.reset() + ", jejíž sklizeň chcete z inventáře prodat " + font.lightBlue() + "(můžete naspat " + font.bold() + "\"vše\"" + font.reset() + font.lightBlue() + ", pro prodej všech sklizní v inventáři)" + font.reset() + ":");
            ui.scanNextLine();

            ui.print("\n");

            //Jestli se načtený řetězec rovná "vše", prodáme vše v jeho inventáři
            if (UI.toLowercaseAscii(ui.getLastString()).equals("vse")) {
                int totalEarning = 0;

                for (int i = 0; i < sellableHarvestIndexes.size(); i++) {
                    totalEarning = totalEarning + player.sellHarvest(ui, market.getCrops().get(sellableHarvestIndexes.get(i)), player.getHarvestInventory().getHarvestInventories().get(sellableHarvestIndexes.get(i)), market);
                }

                //Povedlo se prodat sklizeň
                ui.print(font.bold() + "Prodali jste všechny Vaše sklizně plodin a vydělali jste celkem " + font.cyan() + totalEarning + " Kč" + font.reset() + font.bold() + ".");
                ui.stall();
            }

            //Jinak se zeptáme kterou sklizeň chce prodat
            else {
                Crop chosenCropToSell = market.getMarketCrop(ui.getLastString());

                //Jestli je vybraná jedna z tržních plodin (Metoda getMarketCrop() vrací noCrop instanci, pokud hráč zadá neexistující plodinu)
                if (!chosenCropToSell.getName().equals(Crop.getNoCropInstance().getName())) {

                    //Jestli hráčem vybraná sklizeň k prodeji je vhodná k prodeji (jestli má alespoň jednu sklizeň v inventáři, kterou si vybral)
                    if (sellableHarvestIndexes.contains(market.getIndexOfCrop(chosenCropToSell))) {

                        //Výpis plodiny, kterou hráč vybral na prodej, aby mohl vědět kolik sklizní vybrané plodiny může prodat
                        ui.print("\n" + font.lightBlue() + "Váš počet sklizní plodiny " + font.bold() + chosenCropToSell.getName() + font.reset() + font.lightBlue() + " ve Vašem inventáři je " + font.underline() + player.getHarvestInventory().getInventory(chosenCropToSell, market) + font.reset() + font.lightBlue() + "." + font.reset());
                        //game.player.getHarvestInventory().printIndividualInventory(game.market.getIndexOfCrop(chosenCropToSell), game.ui, game.market, HarvestInventory.getIdealPrintingSpaceOffset(game.market));

                        ui.println("\n\n" + font.bold() + "Zadejte počet sklizní plodiny " + chosenCropToSell.getName() + font.reset() + ", které všechny chcete prodat:");

                        ui.scanNextUInt();

                        ui.print("\n");

                        int amountToSell = ui.getLastUInt();

                        if (amountToSell <= 0) {
                            ui.println(font.red() + "Nezadali jste kladné číslo..." + font.reset());
                            ui.stall();
                        }
                        else if (amountToSell > player.getHarvestInventory().getInventory(chosenCropToSell, market)) {
                            ui.println(font.red() + "Vybrali jste větší počet sklizní než vlastníte..." + font.reset());
                            ui.stall();
                        }
                        else {
                            //Povedlo se prodat sklizeň
                            ui.println(font.bold() + "Prodali jste " + font.underline() + amountToSell + "x" + font.reset() + font.bold() + " sklizeň plodiny " + chosenCropToSell.getName() + " a vydělali jste celkem " + font.cyan() + player.sellHarvest(ui, chosenCropToSell, amountToSell, market) + " Kč" + font.reset() + font.bold() + ".");
                            ui.stall();
                        }
                    }
                    else {
                        ui.println(font.red() + "Vybraná plodina není ve Vašem inventáři..." + font.reset());
                        ui.stall();
                    }
                }
                else {
                    ui.println(font.red() + "Vybraná plodina neexistuje..." + font.reset());
                    ui.stall();
                }
            }

        }
        else {
            ui.println(font.red() + "Váš inventář sklizní je prázdný..." + font.reset());
            ui.stall();
        }
    }
}