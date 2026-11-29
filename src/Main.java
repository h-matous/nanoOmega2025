import game.Game;

/**
 * Toto je program podle zadání <b>Farming simulator 1990</b> z moodlu.
 * <br><br>
 * Hra je dlouhá 100 kol a každé kolo může hráč zasadit, sklidit nebo prodat různé plodiny.
 * <br><br>
 * Když hra skončí, zapíšou se do souboru statistiky a hráč zjistí jestli překonal předchozí rekordy
 * @author Matouš Hruška, C1b
 */
public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}