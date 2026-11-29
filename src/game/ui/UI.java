package game.ui;

import game.market.Market;
import game.player.Player;

import java.text.Normalizer;
import java.util.Calendar;
import java.util.Random;


/**
 * Rozhraní game.ui.UserInterface "uživatelské rozhraní" slouží k deklaraci metod, které budou definováni v třídach např. pro uživatelské rozhraní v konzoli nebo v okně
 */
public interface UI {
    /**
     * Slouží k výpisu řetězce
     * @param str řetězec k výpisu
     */
    void print(String str);

    /**
     * Slouží k výpisu řetězce a nového řádku za ním
     * @param str řetězec k výpisu
     */
    void println(String str);

    /**
     * Metoda introduction slouží k uvítání hráče do hry a k získání jeho jména
     * @return vrací řetězec (String), který obsahuje jméno hráče
     */
    String introduction();

    /**
     * Vypíše stav orné půdy (pozemku) a jeho číslo pořadí ze všech pozemků vlastněných hráčem
     * @param player hráč, kterého se týká výpis
     * @param index číslo pozemku, kterého se týká výpis
     */
    void showFarmlandStats(Player player, int index);

    /**
     * Vypíše informace o průběhu hry
     * @param player hráč, kterého se týká výpis
     * @param market aktuální trh
     * @param round číslo kola, ve kterém výpis probíhá
     * @param amountOfRounds celkový počet kol hry
     */
    void showRoundStats(Player player, Market market, int round, int amountOfRounds);


    /**
     * Slouží k získání akce, kterou vybral hráč
     * @return vrací řetězec (String), který napsal hráč
     */
    String getActionChoice();

    /**
     * Slouží k výpisu celého trhu
     * @param player aktuální hráč
     * @param market aktuální trh
     */
    void showMarket(Player player, Market market);



    /**
     * Načte od uživatele další nezáporné celé (int) číslo
     * Pro více použití lze poslední načtené nezáporné celé číslo získat pomocí metody "getLastUInt()"
     * @return vrácí nezáporné celé (int) číslo, vrátí -1 pokud se nepovede načíst číslo a načtený "řetězec" lze získat pomocí "getLastFaultyUInt()"
     */
    int scanNextUInt();

    /**
     * Načte od uživatele další řetězec (String)
     * Pro více použití lze poslední načtený řetězec získat pomocí metody "getLastString()"
     */
    void scanNextLine();


    /**
     * Pozastaví výpis, aby měl hráč čas na přečtení
     */
    void stall();


    /**
     * Slouží k převodu vstupního řetězce do lépe zpracovatelného stavu (odstraní diakritiku a převede do malých písmen)
     * @param text řetězec, který bude převeden do bezdiakritického malého stavu
     * @return vrací zpracovaný řetězec
     */
    static String toLowercaseAscii(String text) {
        //https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
        String output = Normalizer.normalize(text, Normalizer.Form.NFD);
        output = output.replaceAll("\\p{M}", "");

        output = output.toLowerCase();

        return output;

    }


    /**
     * Slouží k získání generátoru náhodných čísel
     * @return vrací generátor náhodných čísel
     */
    Random getRnd();

    /**
     * Slouží k získání aktuálnímu datumu a času zařízení ve formě zpracovaného řetězce
     * @return Vrací zpracovaný řetězec, který obsahuje aktuální datum a čas
     */
    static String getDateTime() {
        //https://www.geeksforgeeks.org/java-current-date-time/
        Calendar cldr = Calendar.getInstance();

        int day = cldr.get(Calendar.DAY_OF_MONTH);
        int month = (cldr.get(Calendar.MONTH) + 1);
        int year = cldr.get(Calendar.YEAR);

        String date = day + "." + month + "." + year;

        int hour = cldr.get(Calendar.HOUR_OF_DAY);
        int minute = cldr.get(Calendar.MINUTE);
        int second = cldr.get(Calendar.SECOND);

        String time = hour + ":" + (minute < 10 ? "0" : "") + minute + ":" + (second < 10 ? "0" : "") + second;

        return date + " " + time;
    }


    //Reset proměnných

    /**
     * Slouzí k resetování posledního načteného nezáporného celého (int) čísla
     */
    void resetLastUInt();

    /**
     * Slouží k resetování posledního řetězce načteného ze špatně načteného nezáporného celého čísla
     */
    void resetLastFaultyUInt();

    /**
     * Slouží k resetování posledního načteného řetězce
     */
    void resetLastString();



    //Získání posledních načtených hodnot

    /**
     * Slouzí k získání posledního načteného nezáporného celého (int) čísla
     * @return vrácí poslední načtené nezáporné celé (int) číslo, vrátí -1 pokud se poslední načtení nepovedlo
     */
    int getLastUInt();

    /**
     * Slouží k získání posledního řetězce načteného ze špatně načteného nezáporného celého čísla
     * @return vrací poslední řetězec načtený ze špatně načteného nezáporného celého čísla
     */
    String getLastFaultyUInt();

    /**
     * Slouží k získání posledního načteného řetězce
     * @return vrací poslední načtený řetězec
     */
    String getLastString();
}