package finalproject;

/**
 * Represents a player in the High-Roller Casino Lounge.
 * Tracks the player's username, chip balance, and total wins,
 * and supports natural ordering by chip balance for rankings.
 */
public class Player implements Comparable<Player> {
    private String username;
    private int chips;
    private int wins;

    /**
     * Constructs a new Player with a given username and starting chip balance.
     *
     * @param username the unique name identifying the player
     * @param chips    the initial number of chips assigned to the player
     */
    public Player(String username, int chips) {
        this.username = username;
        this.chips = chips;
        this.wins = 0;
    }

    /**
     * Constructs a Player loaded from saved file data with existing chips and wins.
     *
     * @param username the unique name identifying the player
     * @param chips    the player's saved chip balance
     * @param wins     the player's saved win count
     */
    public Player(String username, int chips, int wins) {
        this.username = username;
        this.chips = chips;
        this.wins = wins;
    }

    /**
     * Adjusts the player's chip balance by adding or subtracting the given amount.
     *
     * @param delta the positive or negative chip amount to add to the balance
     */
    public void adjustChips(int delta) {
        this.chips += delta;
    }

    /**
     * Increments the player's total win count by one.
     */
    public void recordWin() {
        this.wins++;
    }

    /**
     * Returns the player's username.
     *
     * @return the player's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the player's current chip balance.
     *
     * @return the current number of chips
     */
    public int getChips() {
        return chips;
    }

    /**
     * Returns the player's total number of wins.
     *
     * @return the total win count
     */
    public int getWins() {
        return wins;
    }

    /**
     * Compares this player to another player for leaderboard sorting.
     * Orders players by descending chip count, breaking ties alphabetically by username.
     *
     * @param other the other Player to compare against
     * @return a negative integer, zero, or positive integer as this player ranks
     *         higher than, equal to, or lower than the specified player
     */
    @Override
    public int compareTo(Player other) {
        if (this.chips != other.chips) {
            return Integer.compare(other.chips, this.chips);
        }
        return this.username.compareToIgnoreCase(other.username);
    }

    /**
     * Returns a formatted summary of the player's username, chips, and wins.
     *
     * @return a string representation of the player
     */
    @Override
    public String toString() {
        return username + " | Chips: " + chips + " | Wins: " + wins;
    }
}
