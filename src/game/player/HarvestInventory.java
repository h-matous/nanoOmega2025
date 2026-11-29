package game.player;

import game.farm.Crop;
import game.market.Market;
import game.ui.UI;
import game.ui.font;


import java.util.ArrayList;

/**
 * Třída game.player.HarvestInventory "inventář sklizně" slouží k uchování kolik sklizně má hráč k případnému prodeji
 */
public class HarvestInventory {
    private ArrayList<Integer> harvestInventories;


    /**
     * Konstruktor vytvoří nový Integer ArrayList, který uchovává počet sklizní hráče pro každou plodinu
     * @param market aktuální trh
     */
    public HarvestInventory(Market market) {
        harvestInventories = new ArrayList<>();

        for (int i = 0; i < market.getCrops().size(); i++) {
            harvestInventories.add(0);
        }
    }

    /**
     * Slouží k přidání sklizně dané plodiny do inventáře hráče
     * @param crop vybraná sklizeň plodiny
     * @param market aktuální trh
     */
    public void addInventory(Crop crop, Market market) {
        int indexOfCrop = market.getIndexOfCrop(crop);

        harvestInventories.set(indexOfCrop, harvestInventories.get(indexOfCrop) + 1);
    }

    /**
     * Slouží k odebrání sklizně dané plodiny do inventáře hráče
     * @param crop vybraná sklizeň plodiny
     * @param market aktuální trh
     */
    public void removeInventory(Crop crop, Market market) {
        int indexOfCrop = market.getIndexOfCrop(crop);

        if (harvestInventories.get(indexOfCrop) > 0) {
            harvestInventories.set(indexOfCrop, harvestInventories.get(indexOfCrop) - 1);
        }

    }

    /**
     * Slouží k získání počtu sklizní hráče dané plodiny
     * @param crop vybraná sklizeň plodiny
     * @param market aktuální trh
     * @return vrací počet sklizní hráče
     */
    public int getInventory(Crop crop, Market market) {
        return harvestInventories.get(market.getIndexOfCrop(crop));
    }

    /**
     * Slouží k zjištějí zdali je sklizňový inventář hráče celý prázdný
     * @return vrací boolean jestli je inventář sklizní prázdný
     */
    public boolean isInventoryEmpty() {
        for (int i = 0; i < harvestInventories.size(); i++) {
            if (harvestInventories.get(i) > 0) return false;
        }

        return true;
    }


    /**
     * Slouží k získání ArrayListu všech sklizní plodin hráče
     * @return vrací Integer ArrayList, který uchovává počet sklizní všech plodin hráče
     */
    public ArrayList<Integer> getHarvestInventories() {
        return harvestInventories;
    }

    /**
     * Slouží k zjištění zdali má hráč vůbec nějakou sklizeň plodiny na indexu
     * @param indexOfCrop index plodiny v trhu/inventáři
     * @return vrací boolean jestli má hráč na indexu plodiny vůbec nějakou sklizeň
     */
    public boolean isAnyInventoryOfCropAtIndex(int indexOfCrop) {
        return harvestInventories.get(indexOfCrop) > 0;
    }


    /**
     * Slouží k nálezu ideálního počtu písmen mezi názvy plodin, aby byli při výpisu, rozumně rozprostřené
     * @param market aktuální trh
     * @return vrací počet celkový písmen, který připadá na každý název plodiny
     */
    private static int getIdealPrintingSpaceOffset(Market market) {
        //Prvně se najde nejdelší název plodiny a poté se uloží do proměnné
        int maxTotalAmountOfChars = 0;

        //Bude iterovat pro názvy všech plodin , vyhledáváme nejdelší název plodiny
        for (int i = 0; i < market.getCrops().size(); i++) {
            if ((market.getCrops().get(i).getName() + ":").length() > maxTotalAmountOfChars) maxTotalAmountOfChars = market.getCrops().get(i).getName().length();
        }

        //Přidáme nějaký offset
        maxTotalAmountOfChars = maxTotalAmountOfChars + 15;

        return maxTotalAmountOfChars;
    }

    /**
     * Slouží k výpisu jednotlivých inventářů sklizní hráče na indexu plodiny
     * @param indexOfCrop index vybrané plodiny
     * @param ui aktuálné používané uživatelské rozhraní
     * @param market aktuální trh
     * @param spaceOffset počet písmen, které připadají na každý název plodiny (lze získat metodou getIdealPrintingSpaceOffset(Market market))
     */
    private void printIndividualInventory(int indexOfCrop, UI ui, Market market, int spaceOffset) {
        String string = "\t" + font.bold() + market.getCrops().get(indexOfCrop).getName() + font.reset() + ":";

        while (string.length() < spaceOffset) string = string + " ";

        string = string + harvestInventories.get(indexOfCrop);

        ui.println(string);
    }


    /**
     * Slouží k výpisu celého inventáře sklizní hráče
     * @param ui aktuálné používané uživatelské rozhraní
     * @param market aktuální trh
     * @param printEmpty boolean "printEmpty" rozhoduje, zdali má vypisovat všechny inventáře (včetně těch, kde nemá žádnou sklizeň) nebo jestli má vypsat jen inventáře u kterých hráč nějakou sklizeň vlastní
     */
    public void printPlayerInventory(UI ui, Market market, boolean printEmpty) {
        ui.print("\n");

        ui.println("Počet sklizní každé plodiny: ");


        int totalAmountOfChars = getIdealPrintingSpaceOffset(market);


        for (int i = 0; i < market.getCrops().size(); i++) {
            //Vypíše inventář sklizně hráče na indexu "i", pouze pokud nějakou sklizeň této plodiny hráč má nebo pokud má svolení vypisovat i inventáře, kde hráč sklizeň nemá (printEmpty)
            if (isAnyInventoryOfCropAtIndex(i) || printEmpty) {
                printIndividualInventory(i, ui, market, totalAmountOfChars);
            }

        }

        ui.print("\n");
    }
}