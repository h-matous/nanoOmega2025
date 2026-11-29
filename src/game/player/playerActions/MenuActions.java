package game.player.playerActions;

import game.market.Market;
import game.player.Player;
import game.ui.UI;
import game.ui.font;

/**
 * Třída game.player.playerActions.MenuActions "akce uživatele, které souvisí s menu" slouží k exekuci kódu akce, kterou si vybral hráč
 */
public class MenuActions {
    /**
     * Slouží k řešení akce "inventář" vyvolanou hráčem, vypíše pomocí uživatelského rozhraní hráčovi jeho inventář sklizní
     * @param player aktuální hráč
     * @param ui aktuální používané uživatelské rozhraní
     * @param market aktuální trh
     */
    public static void inventar(Player player, UI ui, Market market) {
        player.getHarvestInventory().printPlayerInventory(ui, market, true);
        ui.stall();
    }

    /**
     * Slouží k řešení akce "trh" vyvolanou hráčem, vypíše pomocí uživatelského rozhraní hráčovi tržní ceny semen a sklizně všech dostupných plodin
     * @param player aktuální hráč
     * @param ui aktuální používané uživatelské rozhraní
     * @param market aktuální trh
     */
    public static void trh(Player player, UI ui, Market market) {
        ui.showMarket(player, market);
        ui.stall();
    }

    /**
     * Slouží k řešení akce "konec" vyvolanou hráčem, hráče se zeptá kolik kol chce přeskočit, aktualizuje se trh a vrátí se nové aktuální číslo kola
     * @param player aktuální hráč
     * @param ui aktuální používané uživatelské rozhraní
     * @param market aktuální trh
     * @param round aktuální kolo hry
     * @param amountOfRounds celkový počet kol hry
     * @return vrací číslo kola na které se hra nastaví
     */
    public static int konec(Player player, UI ui, Market market, int round, int amountOfRounds) {
        //Počet zbývajících kol do konce hry je rozdíl mezi celkovým počtem kol hry a aktuálním kolem
        int remainingRounds = amountOfRounds - round;

        //Jestliže už je poslední kolo, tak se přeskočí vybírání počtu kol na přeskočení a hra bude ukončena
        if (remainingRounds != 0) {
            ui.print("\n\n");
            ui.println(font.lightBlue() + "Počet kol do konce hry je " + font.bold() + remainingRounds + font.reset() + font.lightBlue() + "." + font.reset());
            ui.print("\n");
            ui.println(font.bold() + "Zadejte počet kol" + font.reset() + ", které chcete přeskočit:");

            int chosenAmountToSkip = ui.scanNextUInt();
            ui.print("\n\n");


            //Jestli zadal kladný počet kol
            if (chosenAmountToSkip > 0) {
                //Jestli hráčem vybraný počet kol je stejný nebo menší než zbývající počet kol do konce hry
                if (chosenAmountToSkip <= remainingRounds) {

                    //Počet iterací je vybraná hodnota hráčem - 1, protože se přidává počet kol, aktualizují pozemky hráče a trh i mimo tuto metodu v gameloopu v metodě "play()" ve třídě "game.Game"
                    for (int i = 0; i < chosenAmountToSkip; i++) {
                        //Přidání dalšího kola
                        round++;


                        player.update(); //Aktualizuje všechny zemědělské pozemky hráče

                        market.updateWholeMarket(ui);
                    }

                    ui.print(font.pink() + "Přeskočili jste celkem " + chosenAmountToSkip + " kol." + font.reset());
                    ui.print("\n\n");

                    ui.scanNextLine();
                }
                else {
                    //Reset posledního zadaného stringu, protože je v něm pořád uloženo "konec", takže by se přidalo navíc kolo v třídě game.Game
                    ui.scanNextLine();
                    ui.resetLastString();

                    ui.println(font.red() + "Nemůžete přeskočit více kol, než zbývá do konce hry..." + font.reset());
                    ui.stall();
                }
            }
            else {
                //Reset posledního zadaného stringu, protože je v něm pořád uloženo "konec", takže by se přidalo navíc kolo v třídě game.Game
                ui.resetLastString();

                ui.println(font.red() + "Nezadali jste kladné číslo..." + font.reset());
                ui.stall();
            }
        }

        return round;
    }


    /**
     * Slouží k řešení akce "help" vyvolanou hráčem, akce postupně hráčovi vypíše jak hra funguje a její pravidla
     * @param ui aktuální používané uživatelské rozhraní
     */
    public static void help(UI ui) {
        ui.print("\n");
        ui.println("Váš cíl je vydělat si na Vaší farmě co nejvíce peněz za omezený počet kol.");
        ui.println("Každé kolo můžete zasadit, sklidit a nebo prodat plodiny.");
        ui.println("Plodiny mají různé ceny osiva, dobu růstu a prodejní cenu sklizně.");

        ui.stall();

        ui.print("\n");

        ui.println("Když se pokusíte zasadit plodinu, nejdříve budete otázání kam chcete plodinu zasadit, poté jakou plodinu chcete zasadit, pokud si vyberete, automaticky Vám budou strženy náklady za semena.");
        ui.println("Pokud chcete zralou plodinu už prodat, nejdříve ji budete muset sklidit, budete otázáni na jakém pozemku chcete plodinu sklidit a poté se Vám přidá Vaše sklizeň do inventáře. (do sila)");
        ui.println("V inventáři může sklizeň zůstat jak dlouho chcete, abyste mohli maximizovat Váš profit.");
        ui.println("Když už máte sklizeň plodiny v inventáři, můžete ji prodat. Budete otázáni jakou sklizeň chcete prodat a hned poté kolik z Vaších sklizní této plodiny chcete prodat.");
        ui.println("Gratulujeme, jestli vše proběhlo úspěšně, vydělali jste si peníze na další plodiny.");


        ui.stall();

        ui.print("\n");

        ui.println("Funguje zde jednoduchý tržní systém...");
        ui.println("Pokud nekupujete semena plodiny, tak je šance, že příští kolo se pro Vás semena stejné plodiny zlevní.");
        ui.println("Podobný princip funguje i u sklizně, pokud jste neprodali sklizeň plodiny, tak je šance, že příští kolo se Vám prodej sklizně stejné plodiny zvýhodní. (prodejní cena sklizně se zvýší)");

        ui.stall();

        ui.print("\n");


        ui.println("Pokud budete kupovat semena plodiny, tak je šance, že se jejich cena zvýší.");
        ui.println("Též pokud budete prodávat sklizeň plodiny, tak je šance, že se její prodejní cena sníží. (prodejní cena sklizně se sníží -> vyděláte si méně)");
        ui.print("\n");
        ui.println("Nejlepší řešení je průběžně střídat plodiny.");

        ui.stall();

        ui.print("\n");


        ui.println(font.bold() + "Akce \"konec\" je velice důležitá" + font.reset() + ", díky ní můžete přeskočit kola a tím vyrostou Vaše plodiny.");
        ui.println("Stačí napsat \"konec\" a poté napsat počet kol, kolik si přejete přeskočit.");
        ui.println(font.bold() + "Hra úplně skončí až když se dostanete na poslední kolo hry a poté znovu napíšete \"konec\"." + font.reset());
        ui.println("Následovně se do souboru zapíšou Vaše statistiky a zjistíte, zdali jste překonali předchozí rekordy.");

        ui.stall();

        ui.print("\n");

        ui.println("Kdykoliv se můžete vrátit a přečíst si tyto pravidla znovu, stačí jen napsat \"help\" při výběru akce. :-)");

        ui.stall();
    }
}
