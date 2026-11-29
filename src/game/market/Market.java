package game.market;

import game.farm.Crop;
import game.ui.UI;

import java.util.ArrayList;

/**
 * Třída game.market.Market "trh" slouží k uchování všech plodin na trhu a spravuje jejich cenu
 */
public class Market {

    private final ArrayList<Crop> crops;

    /**
     * Bezparametrický konstruktor, který slouží k přidání všech plodin do trhu
     */
    public Market() {

        //Tvorba všech plodin

        crops = new ArrayList<>();

        //Mrkev, ~1 kg semen na ha (~7000 - ~10000 Kč za kg semen, roste ~80 - ~110 dnů / 20 (20 dní každé kolo) = herní doba růstu (počet kol) = 5)
        crops.add(new Crop("Mrkev", 8000, 5, 120000, false));      //Mrkev:     8000 Kč semena, 5 kol,  120000 Kč výdělek
        crops.add(new Crop("Kukuřice", 6000, 5, 90000, false));    //Kukuřice:  6000 Kč semena, 5 kol,   90000 Kč výdělek
        crops.add(new Crop("Pšenice", 3000, 7, 80000, false));     //Pšenice:   3000 Kč semena, 7 kol,   80000 Kč výdělek
        crops.add(new Crop("Žito", 2500, 6, 70000, false));        //Žito:      2500 Kč semena, 6 kol,   70000 Kč výdělek
        crops.add(new Crop("Ječmen", 2500, 6, 75000, false));      //Ječmen:    2500 Kč semena, 6 kol,   75000 Kč výdělek
        crops.add(new Crop("Brambory", 12000, 6, 150000, false));  //Brambory: 12000 Kč semena, 6 kol,  150000 Kč výdělek
        crops.add(new Crop("Rajčata", 10000, 4, 180000, false));   //Rajčata:  10000 Kč semena, 4 kola, 180000 Kč výdělek
        crops.add(new Crop("Okurky", 9000, 4, 160000, false));     //Okurky:    9000 Kč semena, 4 kola, 160000 Kč výdělek


        /*
        Staré hodnoty
        //Mrkev, ~1 kg semen na ha (~21000 - ~32000 Kč za kg semen, roste ~80 - ~110 dnů / 20 (20 dní každé kolo) = herní doba růstu (počet kol) = 5)
        crops.add(new Crop("Mrkev", 28500, 5, 240000, false));    //Mrkev:    28500 Kč semena, 5 kol,  240000 Kč výdělek
        crops.add(new Crop("Kukuřice", 15000, 5, 80000, false));  //Kukuřice: 15000 Kč semena, 5 kol,   80000 Kč výdělek
        crops.add(new Crop("Pšenice", 10000, 6, 40000, false));   //Pšenice:  10000 Kč semena, 6 kol,   40000 Kč výdělek
        crops.add(new Crop("Žito", 8000, 5, 35000, false));       //Žito:      8000 Kč semena, 5 kol,   35000 Kč výdělek
        crops.add(new Crop("Ječmen", 12000, 5, 45000, false));    //Ječmen:   12000 Kč semena, 5 kol,   45000 Kč výdělek
        crops.add(new Crop("Brambory", 25000, 6, 120000, false)); //Brambory: 25000 Kč semena, 6 kol,  120000 Kč výdělek
        crops.add(new Crop("Rajčata", 18000, 4, 150000, false));  //Rajčata:  18000 Kč semena, 4 kola, 150000 Kč výdělek
        crops.add(new Crop("Okurky", 12000, 4, 90000, false));    //Okurky:   12000 Kč semena, 4 kola,  90000 Kč výdělek
        */
    }



    //Tyto metody jsou potřeba, protože plodiny, které mají uložené objekty třídy game.farm.Farmland, mohou obsahovat staré ceny semen/sklizně dané plodiny

    /**
     * Slouží k získání tržní plodiny ze starší neaktualizované plodiny
     * @param oldCrop starší neaktualizovaná plodina
     * @return vrací tržní plodinu (Crop)
     */
    public Crop getMarketCrop(Crop oldCrop) {

        for (int i = 0; i < crops.size(); i++) {
            if (crops.get(i).getName().equals(oldCrop.getName())) { //Jestli se našla hledaná plodina se stejným jménem
                return crops.get(i);
            }
        }

        return Crop.getNoCropInstance();
    }

    /**
     * Slouží k získání tržní plodiny z názvu plodiny
     * @param cropName název plodin
     * @return vrací tržní plodinu (Crop)
     */
    public Crop getMarketCrop(String cropName) {

        for (int i = 0; i < crops.size(); i++) {
            if (UI.toLowercaseAscii(crops.get(i).getName()).equals(UI.toLowercaseAscii(cropName))) { //Jestli se našla hledaná plodina se stejným jménem
                return crops.get(i);
            }
        }

        return Crop.getNoCropInstance();
    }



    /**
     * Slouží k zjištění indexu plodiny v trhu
     * @param crop vybraná plodina (Crop)
     * @return vrací index (int) vybrané plodiny
     */
    public int getIndexOfCrop(Crop crop) {
        for (int i = 0; i < crops.size(); i++) {
            if (crops.get(i).getName().equals(crop.getName())) return i;
        }

        return -1;
    }



    /**
     * Slouží k aktualizaci trhu,
     * aby se cena semen jen nezvětšovala a cena sklizní jen nezmenšovala,
     * tak se cena semen bude zpátky zmenšovat a cena sklizně zpátky zvětšovat,
     * jen pokud semena minulé kolo nebyly koupeny nebo pokud sklizeň minulé kolo nebyla prodána
     * @param ui aktuální používané uživatelské rozhraní
     */
    public void updateWholeMarket(UI ui) {
        //tato metoda je určená na volání na konci každého kola

        //Iterace každé tržní plodiny
        for (int i = 0; i < crops.size(); i++) {

            Crop updatedCrop = crops.get(i);

            //Semena

            //Může se změnit maximálně o 10 %
            double percentage = ui.getRnd().nextDouble(0.0, 10.0) * 0.01;

            //Je 50% šance, že se cena nezmění
            if (ui.getRnd().nextBoolean()) percentage = 0.0;


            //Zlevnění o určitou část originální ceny semen, pokud nebyly semena plodiny toto kolo zakoupena
            if (!crops.get(i).isSeedsBoughtThisRound()) {
                updatedCrop.setSeedPrice((int) (crops.get(i).getSeedPrice() - crops.get(i).getSeedPrice() * percentage));
            }



            //Sklizeň

            //Může se změnit maximálně o 5 %
            percentage = ui.getRnd().nextDouble(5.0) * 0.01;

            //Je 50% šance, že se cena nezmění
            if (ui.getRnd().nextBoolean()) percentage = 0.0;

            //Zvýšení ceny o určitou část originální ceny sklizně, pokud nebyla sklizeň plodiny toto kolo prodána
            if (!crops.get(i).isHarvestSoldThisRound()) {
                updatedCrop.setSellingPrice((int) (crops.get(i).getSellingPrice() + crops.get(i).getSellingPrice() * percentage));
            }


            //Reset
            updatedCrop.setSeedsBoughtThisRound(false);
            updatedCrop.setHarvestSoldThisRound(false);


            crops.set(i, updatedCrop);
        }
    }

    /**
     * Slouží k přídání celkového výdělku z prodeje sklizně u vybrané plodiny
     * využíváno u statistik, kdy se najde nejvýdělečnější plodina
     * @param crop vybraná plodina (Crop)
     * @param earning částka, která se přidává (int)
     */
    public void addToTotalEarningOfCrop(Crop crop, int earning) {
        int indexOfCrop = getIndexOfCrop(crop);
        Crop editedCrop = crops.get(indexOfCrop);

        editedCrop.addToTotalEarning(earning);
        crops.set(indexOfCrop, editedCrop);
    }

    /**
     * Slouží k změně tržní ceny semen plodin,
     * prvně se vybere o kolik procent se cena může změnit,
     * poté je 50% šance jestli se cena vážně změní
     * a nakonec se změní cena o danou hodnotu
     * @param ui aktuální používané uživatelské rozhraní
     * @param crop vybraná plodina (Crop) u které se koupilo osivo
     */
    public void updateSeedMarket(UI ui, Crop crop) {
        Crop updatedCropSeed = getMarketCrop(crop);

        //Může se změnit maximálně o 80 %
        double percentage = ui.getRnd().nextDouble(80.0) * 0.01;

        //Je 50% šance, že se cena nezmění
        if (ui.getRnd().nextBoolean()) percentage = 0.0;


        //Změna na trhu
        updatedCropSeed.setSeedPrice((int) (updatedCropSeed.getSeedPrice() + updatedCropSeed.getSeedPrice() * percentage));

        updatedCropSeed.setSeedsBoughtThisRound(true);

        crops.set(getIndexOfCrop(updatedCropSeed), updatedCropSeed);
    }

    /**
     * Slouží k změně tržní ceny sklizně plodin,
     * prvně se vybere o kolik procent se cena může změnit,
     * poté je 50% šance jestli se cena vážně změní
     * a nakonec se změní cena o danou hodnotu
     * @param ui aktuální používané uživatelské rozhraní
     * @param crop vybraná plodina (Crop) u které se koupilo osivo
     */
    public void updateHarvestMarket(UI ui, Crop crop) {
        Crop updatedCropHarvest = getMarketCrop(crop);

        //Může se změnit maximálně o 50 %
        double percentage = ui.getRnd().nextDouble(50.0) * 0.01;

        //Je 50% šance, že se cena nezmění
        if (ui.getRnd().nextBoolean()) percentage = 0.0;


        //Změna na trhu
        updatedCropHarvest.setSellingPrice((int) (updatedCropHarvest.getSellingPrice() - updatedCropHarvest.getSellingPrice() * percentage));

        updatedCropHarvest.setHarvestSoldThisRound(true);

        crops.set(getIndexOfCrop(updatedCropHarvest), updatedCropHarvest);
    }

    /**
     * Slouží k zjištění nejmenší tržní ceny semen
     * Použití v potenciálním dřívějším ukončení gameloopu (pokud hráč nebude mít dostatek peněz k zakoupení nových semen na plodinu a zároveň nebude mít žádnou plodinu zasazenou, může se ukončit gameloop dříve)
     * @return vrací nejmenší tržní cenu osiva ze všech plodin (int)
     */
    public int getLowestCropSeedPrice() {
        int result = crops.getFirst().getSeedPrice();

        for (int i = 0; i < crops.size(); i++) {
            if (crops.get(i).getSeedPrice() < result) {
                result = crops.get(i).getSeedPrice();
            }
        }

        //Vrací cenu nejlevnějšího semena ze všech plodin
        return result;
    }

    /**
     * Slouží k získání Crop ArrayListu, který obsahuje všechny tržní plodiny
     * @return vrací Crop ArrayList všech tržních plodin
     */
    public ArrayList<Crop> getCrops() {
        return crops;
    }


    /**
     * Slouží k nalezení dosavad nejvýdělečnější sklizně plodiny
     * @return vrátí nejvýdělečnější plodinu (Crop)
     */
    public Crop getMostEarningCrop() {
        Crop result = Crop.getNoCropInstance();

        for (int i = 0; i < crops.size(); i++) {
            if (crops.get(i).getTotalEarning() > result.getTotalEarning()) result = crops.get(i);
        }

        return result;
    }
}