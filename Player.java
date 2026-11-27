public class Player implements Comparable<Player> {
    private String username;
    private int chips;
    private int wins;

    public Player(String username, int chips) {
        this.username = username;
        this.chips = chips;
        this.wins = 0;
    }

    public Player(String username, int chips, int wins) {
        this.username = username;
        this.chips = chips;
        this.wins = wins;
    }

    public void adjustChips(int delta) {
        this.chips += delta;
    }

    public void recordWin() {
        this.wins++;
    }

    public String getUsername() { return username; }
    public int getChips() { return chips; }
    public int getWins() { return wins; }

    @Override
    public int compareTo(Player other) {
        if (this.chips != other.chips) {
            return Integer.compare(other.chips, this.chips); // highest chips first
        }
        return this.username.compareToIgnoreCase(other.username);
    }

    @Override
    public String toString() {
        return username + " | Chips: " + chips + " | Wins: " + wins;
    }
}