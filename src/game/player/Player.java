package game.player;

import game.farm.*;
import game.market.Market;
import game.ui.UI;

import java.util.ArrayList;

/**
 * Třída game.player.Player "hráč" slouží k uchování vlastností hráče a jeho pozemků (farmlands)
 */
public class Player {
    private final String name;

    private final int initialBudget;
    private int amountOfMoney;

    //Inventář sklizní
    private HarvestInventory harvestInventory;

    //Hráč vlastní pole
    ArrayList<Farmland> farmlands;


    /**
     * Konstruktor slouží k nastavení parametrů hráče
     * @param name jméno hráče
     * @param initialBudget počáteční rozpočet hráče
     * @param amountOfFarmlands počet orných pozemků
     * @param market aktuální trh k vytvoření inventáře sklizně
     */
    public Player(String name, int initialBudget, int amountOfFarmlands, Market market) {
        this.name = name;

        this.initialBudget = initialBudget;

        amountOfMoney = this.initialBudget;

        harvestInventory = new HarvestInventory(market);


        farmlands = new ArrayList<>();

        for (int i = 0; i < amountOfFarmlands; i++) {
            farmlands.add(new Farmland());
        }
    }


    /**
     * Slouží k aktualizaci stavu všech pozemků hráče, určeno k spuštění každé kolo
     */
    public void update() {
        for (int i = 0; i < farmlands.size(); i++) {
            Farmland updatedFarmland = farmlands.get(i);

            updatedFarmland.update();

            farmlands.set(i, updatedFarmland);
        }
    }

    /**
     * Slouží k zjištění zdali jsou všechny pozemky aktuálně bez plodiny
     * @return vrací boolean zdali jsou všechny pozemky hráče prázdné
     */
    public boolean areAllFarmlandsEmpty() {
        //Využito v potenciálním dřívějším ukončení gameloopu (pokud hráč nebude mít dostatek peněz k zakoupení nových semen na plodinu a zároveň nebude mít žádnou plodinu zasazenou, může se ukončit gameloop dříve)
        for (int i = 0; i < farmlands.size(); i++) {
            if (!farmlands.get(i).getCurrentCrop().isNoCrop()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Slouží k zjištění zdali je alespoň jeden pozemek aktuálně bez plodiny (zdali lze do alespoň jednoho pozemku zasadit plodinu)
     * @return vrací boolean zdali je alespoň jeden pozemek prázdný
     */
    public boolean isAnyFarmlandEmpty() {
        for (int i = 0; i < farmlands.size(); i++) {
            if (farmlands.get(i).getCurrentCrop().isNoCrop()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Slouží k zjištění zdali alespoň jeden pozemek obsahuje plodinu, kterou lze sklidit (už je zralá)
     * @return vrací boolean zdali je alespoň jeden pozemek, který obsahuje zralou plodinu
     */
    public boolean isAnyFarmlandHarvestable() {
        for (int i = 0; i < farmlands.size(); i++) {
            if (farmlands.get(i).isHarvestable()) {
                return true;
            }
        }

        return false;
    }


    /**
     * Zasadit plodinu do orné půdy
     * @param ui aktuálné používané uživatelské rozhraní
     * @param crop vybrané osivo plodiny
     * @param farmlandIndex číslo pozemku hráče
     * @param player aktuální hráč
     * @param market aktuální trh
     */
    public void plantToFarmland(UI ui, Crop crop, int farmlandIndex, Player player, Market market) {
        Farmland editedFarmland = farmlands.get(farmlandIndex);

        amountOfMoney = amountOfMoney - editedFarmland.plant(ui, crop, player, market);

        farmlands.set(farmlandIndex, editedFarmland);
    }


    /**
     * Sklidit plodinu na orné půdě
     * @param farmlandIndex číslo pozemku hráče
     * @param market aktuální trh
     */
    public void harvestFarmland(int farmlandIndex, Market market) {
        Farmland editedFarmland = farmlands.get(farmlandIndex);

        harvestInventory.addInventory(editedFarmland.getCurrentCrop(), market);

        editedFarmland.harvest();

        farmlands.set(farmlandIndex, editedFarmland);
    }


    /**
     * Prodat sklizeň, takže také aktualizovat trh
     * @param ui aktuálné používané uživatelské rozhraní
     * @param crop vybraná sklizeň plodiny k prodeji
     * @param amount počet sklizní vybrané plodiny k prodeji
     * @param market aktuální trh
     * @return vrací výnos sklizně
     */
    public int sellHarvest(UI ui, Crop crop, int amount, Market market) {
        int earning = 0;

        for (int i = 0; i < amount; i++) {

            //Jestli už nemá, žádnou sklizeň, ukončíme cyklus
            if (harvestInventory.getInventory(crop, market) <= 0) break;

            earning = earning + market.getMarketCrop(crop).getSellingPrice();

            //Aktualizace trhu po prodání plodiny
            market.updateHarvestMarket(ui, crop);

            harvestInventory.removeInventory(crop, market);

        }

        market.addToTotalEarningOfCrop(crop, earning);

        amountOfMoney = amountOfMoney + earning;

        return earning;

    }


    //Gettery

    /**
     * Slouží k získání jména hráče
     * @return vrací jméno hráče
     */
    public String getName() {
        return name;
    }

    /**
     * Slouží k získání celkového rozpočtu hráče
     * @return vrací počet peněz (int), které vlastní hráč
     */
    public int getAmountOfMoney() {
        return amountOfMoney;
    }

    /**
     * Slouží k získání celkového výdělku hráče
     * Počet peněz bez počátečního rozpočtu je celkový výdělěk
     * @return vrací celkový výdělelek hráče
     */
    public int getTotalEarnings() {
        return amountOfMoney - initialBudget;
    }

    /**
     * Slouží k získání Farmland ArrayListu hráče
     * @return vrací ArrayList všech orných pozemků hráče
     */
    public ArrayList<Farmland> getFarmlands() {
        return farmlands;
    }

    /**
     * Slouží k získání inventáře sklizní hráče
     * @return vrací objekt třídy HarvestInventory s inventářem sklizní hráče
     */
    public HarvestInventory getHarvestInventory() {
        return harvestInventory;
    }


    /**
     * Slouží k získání celkového počtu zasazených plodin
     * Využíváno u statistik
     * @return vrací celkový počet zasazených plodin hráče (int)
     */
    public int getAmountOfPlantedCrops() {
        int total = 0;

        for (int i = 0; i < farmlands.size(); i++) {
            total = total + farmlands.get(i).getAmountOfPlantedCrops();
        }

        return total;
    }

    /**
     * Slouží k získání celkového počtu sklizených plodin
     * Využíváno u statistik
     * @return vrací celkový počet sklizených plodin hráče (int)
     */
    public int getAmountOfHarvestedCrops() {
        int total = 0;

        for (int i = 0; i < farmlands.size(); i++) {
            total = total + farmlands.get(i).getAmountOfHarvestedCrops();
        }

        return total;
    }
}