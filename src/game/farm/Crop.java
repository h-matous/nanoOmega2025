package game.farm;

import game.market.Market;
import game.player.Player;
import game.ui.font;

/**
 * Třída "game.farm.Crop" slouží k uchování vlastnosti plodiny (název, cena semen, délka růstu, cena prodeje sklizně, atd...)
 */
public class Crop {
    //Tato třída předpokládá, že každé pole má stejnou plochu (1 ha = 10000 m²)

    private final String name; //Název
    private int seedPrice; //Cena osiva
    private final int growingTime; //Délka růstu plodiny (v počtu herních kol)
    private int sellingPrice; //Prodejní cena plodiny

    private final boolean isNoCrop;

    //Celkový výdělek hráče z této plodiny
    private int totalEarning;


    //Využito u trhu
    private boolean seedsBoughtThisRound;
    private boolean harvestSoldThisRound;


    /**
     * Konstruktor slouží k tomu, aby nastavil vlastnosti plodiny
     * @param name název plodiny
     * @param seedPrice počáteční cena osiva plodiny na 1 ha
     * @param growingTime celková délka růstu plodiny
     * @param sellingPrice počáteční prodejní cena sklizně plodiny
     * @param isNoCrop zdali je to "žádná plodina"
     */
    public Crop(String name, int seedPrice, int growingTime, int sellingPrice, boolean isNoCrop) {

        this.name = name;
        this.seedPrice = seedPrice;
        this.growingTime = growingTime;
        this.sellingPrice = sellingPrice;

        this.isNoCrop = isNoCrop;

        totalEarning = 0;

        seedsBoughtThisRound = false;
        harvestSoldThisRound = false;

    }


    /**
     * Slouží k získání instance žádné plodiny
     * Žádná plodina na orné půdě (volná orná půda)
     * @return vrací plodinu (Crop), která je žádná plodina
     */
    public static Crop getNoCropInstance() {
        Crop noCrop = new Crop(font.red() + "žádná plodina" + font.reset(), 0, 0, 0, true);

        noCrop.totalEarning = 0;
        noCrop.seedsBoughtThisRound = false;
        noCrop.harvestSoldThisRound = false;

        return noCrop;
    }


    /**
     * Slouží k získání zkrášleného názvu plodiny
     * Využívá se při vypisování trhu
     * @param market aktuální trh
     * @param indexOfCrop index vybrané plodiny v trhu
     * @return vrací řetězec (String), zkrášleného názvu plodiny
     */
    public static String getPrettyCropName(Market market, int indexOfCrop) {
        return font.bold() + market.getCrops().get(indexOfCrop).getName() + ":" + font.reset();
    }

    /**
     * Slouží k získání zkrášlené ceny semen plodin
     * Využívá se při vypisování trhu
     * @param player aktuální hráč
     * @param market aktuální trh
     * @param indexOfCrop index vybrané plodiny v trhu
     * @return vrací řetězec (String), zkrášlené ceny semen plodin
     */
    public static String getPrettySeedPrice(Player player, Market market, int indexOfCrop) {
        String string = font.green();

        if (player.getAmountOfMoney() < market.getCrops().get(indexOfCrop).getSeedPrice()) string = font.red();


        string = string + market.getCrops().get(indexOfCrop).getSeedPrice() + " Kč" + font.reset();

        return string;
    }

    /**
     * Slouží k získání zkrášlené prodejní ceny sklizní plodin
     * Využívá se při vypisování trhu
     * @param player aktuální hráč
     * @param market aktuální trh
     * @param indexOfCrop index vybrané plodiny v trhu
     * @return vrací řetězec (String), zkrášlené prodejní ceny sklizní plodin
     */
    public static String getPrettySellingPrice(Player player, Market market, int indexOfCrop) {
        String string = font.green();

        //Jestli nemá žádnou sklizeň plodiny na pozici indexOfCrop
        if (!player.getHarvestInventory().isAnyInventoryOfCropAtIndex(indexOfCrop)) {

            //Jestli nemá peníze na semena plodiny, zobrazíme červeně
            if (player.getAmountOfMoney() < market.getCrops().get(indexOfCrop).getSeedPrice()) string = font.red();
                //Zobrazíme žlutě, pokud má peníze na semena plodiny (má peníze na semena, pokud ji vypěstuje, bude moci sklizeň prodat)
            else if (player.getAmountOfMoney() >= market.getCrops().get(indexOfCrop).getSeedPrice()) string = font.yellow();
        }
        //Jinak zobrazíme zeleně, pokud má sklizeň plodiny v inventáři (může ji prodat)

        string = string + market.getCrops().get(indexOfCrop).getSellingPrice() + " Kč" + font.reset();

        return string;
    }


    //Gettery a Settery

    /**
     * Slouží k získání názvu plodiny
     * @return vrací název plodiny
     */
    public String getName() {
        return name;
    }

    /**
     * Slouží k získání ceny osiva plodiny
     * @return vrací cenu semen plodiny na 1 ha
     */
    public int getSeedPrice() {
        return seedPrice;
    }

    /**
     * Slouží k nastavení ceny osiva plodiny
     * @param seedPrice cena osiva na kterou se má nastavit
     */
    public void setSeedPrice(int seedPrice) {
        this.seedPrice = seedPrice;
    }

    /**
     * Slouží k získání délky růstu plodiny
     * @return vrací délku růstu plodiny (v počtu kol)
     */
    public int getGrowingTime() {
        return growingTime;
    }

    /**
     * Slouží k získání prodejní ceny sklizně plodiny
     * @return vrací prodejní cenu sklizně plodiny, která je sklizena z 1 ha orné půdy
     */
    public int getSellingPrice() {
        return sellingPrice;
    }

    /**
     * Slouží k nastavení prodejní ceny sklizně plodiny
     * @param sellingPrice prodejní cena sklizně plodiny ne kterou se má nastavit
     */
    public void setSellingPrice(int sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    /**
     * Slouží k zjištění zdali je plodina "žádná plodina"
     * @return vrací boolean zdali nic na pozemku není
     */
    public boolean isNoCrop() {
        return isNoCrop;
    }


    //Využíváno u statistik

    /**
     * Slouží k přidání celkového výdělku z prodeje sklizně plodiny
     * @param value cena za kterou byla sklizeň plodiny prodána
     */
    public void addToTotalEarning(int value) {
        totalEarning = totalEarning + value;
    }

    /**
     * Slouží k zjištění celkového výdělku z prodeje sklizně plodiny
     * @return vrací celkový výdělek z prodeje sklizně plodiny
     */
    public int getTotalEarning() {
        return totalEarning;
    }

    //Využito u trhu

    /**
     * Slouží k zjištění zdali byly toto kolo zakoupeny semena určité plodiny
     * @return vrací boolean zdali bylo zakoupeno osivo
     */
    public boolean isSeedsBoughtThisRound() {
        return seedsBoughtThisRound;
    }

    /**
     * Slouží k nastavení zdali toto kolo byli zakoupeny semena plodiny
     * @param seedsBoughtThisRound boolean jestli byly semena toto kolo zakoupeny
     */
    public void setSeedsBoughtThisRound(boolean seedsBoughtThisRound) {
        this.seedsBoughtThisRound = seedsBoughtThisRound;
    }

    /**
     * Slouží k zjištění zdali byla toto kolo prodána sklizeň určité plodiny
     * @return vrací boolean zdali byla prodána sklizeň
     */
    public boolean isHarvestSoldThisRound() {
        return harvestSoldThisRound;
    }

    /**
     * Slouží k nastavení zdali toto kolo byla prodána sklizeň plodiny
     * @param harvestSoldThisRound boolean jestli byla sklizeň plodiny toto kolo prodána
     */
    public void setHarvestSoldThisRound(boolean harvestSoldThisRound) {
        this.harvestSoldThisRound = harvestSoldThisRound;
    }
}