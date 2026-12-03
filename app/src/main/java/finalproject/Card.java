package finalproject;

/**
 * Represents a standard playing card with a suit, rank, and Blackjack point value.
 */
public class Card {
    private String suit;
    private String rank;
    private int value;

    /**
     * Constructs a new Card with the specified suit, rank, and point value.
     *
     * @param suit  the suit of the card (e.g., Hearts, Diamonds, Clubs, Spades)
     * @param rank  the rank of the card (e.g., 2 through 10, Jack, Queen, King, Ace)
     * @param value the numeric Blackjack point value of the card
     */
    public Card(String suit, String rank, int value) {
        this.suit = suit;
        this.rank = rank;
        this.value = value;
    }

    /**
     * Returns the Blackjack point value of this card.
     *
     * @return the card's point value
     */
    public int getBlackjackValue() {
        return value;
    }

    /**
     * Returns a human-readable description of the card (e.g., "Ace of Spades").
     *
     * @return the rank and suit of the card
     */
    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}
