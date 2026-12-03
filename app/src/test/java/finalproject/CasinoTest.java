package finalproject;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

/**
 * JUnit 5 test suite for High-Roller Casino Lounge data structures and logic.
 */
public class CasinoTest {

    @BeforeEach
    public void setUpPlayers() {
        Main.registerPlayer("Alice", 500);
        Main.registerPlayer("Bob", 1000);
        Main.registerPlayer("Charlie", 250);
    }

    @Test
    public void testPlayerAdjustChipsAndWins() {
        Player p = new Player("TestUser", 500);
        p.adjustChips(200);
        assertEquals(700, p.getChips());

        p.adjustChips(-300);
        assertEquals(400, p.getChips());

        p.recordWin();
        assertEquals(1, p.getWins());
    }

    @Test
    public void testCardBlackjackValue() {
        Card ace = new Card("Spades", "Ace", 11);
        assertEquals(11, ace.getBlackjackValue());
        assertEquals("Ace of Spades", ace.toString());
    }

    @Test
    public void testRegisterAndFindPlayer() {
        Main.registerPlayer("Diana", 600);
        Player found = Main.findPlayer("Diana");
        assertNotNull(found);
        assertEquals(600, found.getChips());
        assertNull(Main.findPlayer("NonExistentUser"));
    }

    @Test
    public void testBonusQueueFIFO() {
        Player first = Main.findPlayer("Alice");
        Player second = Main.findPlayer("Charlie");
        int aliceBefore = first.getChips();
        int charlieBefore = second.getChips();

        Main.joinBonusLine(first);
        Main.joinBonusLine(second);

        Main.processNextBonus();
        assertEquals(aliceBefore + 100, first.getChips());

        Main.processNextBonus();
        assertEquals(charlieBefore + 100, second.getChips());
    }

    @Test
    public void testInsertionSortDescendingChips() {
        ArrayList<Player> list = new ArrayList<>();
        list.add(new Player("Low", 100));
        list.add(new Player("High", 900));
        list.add(new Player("Mid", 500));

        Main.insertionSort(list);

        assertEquals("High", list.get(0).getUsername());
        assertEquals("Mid", list.get(1).getUsername());
        assertEquals("Low", list.get(2).getUsername());
    }

    @Test
    public void testHandTotalWithAces() {
        ArrayList<Card> hand = new ArrayList<>();
        hand.add(new Card("Hearts", "Ace", 11));
        hand.add(new Card("Spades", "King", 10));
        assertEquals(21, Main.getHandTotal(hand));

        hand.add(new Card("Clubs", "5", 5));
        assertEquals(16, Main.getHandTotal(hand));
    }
}
