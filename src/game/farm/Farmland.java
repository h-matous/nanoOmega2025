package game.farm;

import game.market.Market;
import game.player.Player;
import game.ui.UI;
import game.ui.font;


/**
 * Třída game.farm.Farmland "orná půda (pozemek)" slouží k uchování plodiny "game.farm.Crop" na orné půdě a ovládá její růst
 */
public class Farmland {
    private Crop currentCrop; //Aktuální úroda
    private int growingTime; //Jak dlouho úroda rostla (v herních kolech)

    private boolean canHarvest;

    //Jen u dané orné půdy
    private int amountOfPlantedCrops;
    private int amountOfHarvestedCrops;


    /**
     * Bezparametrický konstruktor nastaví aktuální plodinu ze začátku na žádnou plodinu
     */
    public Farmland() {
        currentCrop = Crop.getNoCropInstance();
        growingTime = 0;

        canHarvest = false;
    }



    /**
     * Slouží k aktualizování pozemku, přidá délku růstu plodiny a zkontroluje zdali už je mozné plodinu sklidit
     * Tato metoda je určena pro volání po každém kole
     */
    public void update() {

        //Jestli půda není bez plodiny
        if (!currentCrop.isNoCrop()) {

            //Jestli je doba růstu plodiny na poli menší než doba růstu plodiny, přidáme dobu růstu na poli (nemusíme přidávat po tom co už vyrostla)
            if (currentCrop.getGrowingTime() > growingTime) {
                growingTime++; //Začalo další kolo, takže se přidá k délce růstu 1 kolo
            }

            //Jestli roste plodina na poli stejně dlouho nebo déle než doba růstu plodiny, tak je možné ji sklidit
            if (currentCrop.getGrowingTime() <= growingTime) {
                canHarvest = true;
            }

        }
    }


    /**
     * Slouží k zasazení semen plodin do orné půdy, tím i zároveň zakoupit semena/osivo, tím zároveň aktualizovat trh
     * @param ui aktuální používané uživatelské rozhraní
     * @param crop plodina k zasazení do orné půdy
     * @param player aktuální hráč
     * @param market aktuální trh
     * @return celé nezáporné číslo (int), vrací náklady za semena pokud se povedlo zasadit, pokud se nic nezasadilo, vrací 0
     */
    public int plant(UI ui, Crop crop, Player player, Market market) { //Vrací náklady za semena pokud lze zasadit (pokud je orná půda volná a zároveň pokud má hráč peníze na semena dané plodiny), vrátí 0 pokud se nic nezasadilo
        int cost = 0;

        //Jestli lze zasadit (pokud je orná půda volná a zároveň pokud má hráč peníze na semena dané plodiny)
        if (currentCrop.isNoCrop() && market.getMarketCrop(crop).getSeedPrice() <= player.getAmountOfMoney()) {

            cost = market.getMarketCrop(crop).getSeedPrice();

            //Aktualizace trhu po koupi semen plodiny
            market.updateSeedMarket(ui, crop);

            currentCrop = market.getMarketCrop(crop);
            growingTime = 0;

            canHarvest = false;

            amountOfPlantedCrops++;
        }

        return cost;
    }


    /**
     * Slouží k sklizení sklizně plodiny z orné půdy
     */
    public void harvest() {
        //Jestli lze sklidit (pokud už plodina vyrostla)
        if (canHarvest) {

            currentCrop = Crop.getNoCropInstance();
            growingTime = 0;

            canHarvest = false;

            amountOfHarvestedCrops++;
        }
    }


    /**
     * Slouží k výpisu kolik kol zbývá do plné zralosti plodiny na poli (orné půdě)
     * @return vrací barevný řetězec s číslem kolik kol zbývá do doby, kdy bude moci hráč plodinu sklidit
     */
    public String timeLeftUntilGrowth() {
        String output;

        int remainingTime = currentCrop.getGrowingTime() - growingTime;

        if (currentCrop.isNoCrop()) {
            output = font.strikethrough() + font.red() + "..." + font.reset();
            return output;
        }
        else {
            if (remainingTime > 2) output = font.red();
            else if (remainingTime > 0) output = font.yellow();
            else output = font.green();

        }

        output = output + remainingTime + font.reset();

        return output;
    }


    /**
     * Slouží k zjištění zdali může hráč ornou půdu sklidit
     * @return vrací boolean, zdali může hráč sklidit plodinu na orné půdě
     */
    public boolean isHarvestable() {
        return canHarvest;
    }

    /**
     * Slouží k získání aktuální plodiny, která se vyskytuje na orné půdě
     * @return vrací plodinu (Crop), která se vyskytuje na pozemku
     */
    public Crop getCurrentCrop() {
        return currentCrop;
    }



    //Využití u statistik

    /**
     * Slouží k zjištění celkového počtu zasazení plodin do tohoto pozemku
     * @return vrací celé nezáporné číslo (int) s celkovým počtem zasazených plodin do tohoto pozemku
     */
    public int getAmountOfPlantedCrops() {
        return amountOfPlantedCrops;
    }

    /**
     * Slouží k zjištění celkového počtu sklizení plodin z tohoto pozemku
     * @return vrací celé nezáporné číslo (int) s celkovým počtem sklizených plodin z tohoto pozemku
     */
    public int getAmountOfHarvestedCrops() {
        return amountOfHarvestedCrops;
    }
}