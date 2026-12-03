package finalproject;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * Console-based driver for the High-Roller Casino Lounge.
 * Manages player registration and lookup, a FIFO cashier bonus queue,
 * a LIFO deck stack for Blackjack, a custom insertion-sorted leaderboard,
 * and persistent file storage.
 */
public class Main {
    private static ArrayList<Player> allPlayers = new ArrayList<>();
    private static HashMap<String, Player> playerMap = new HashMap<>();
    private static LinkedList<Player> bonusQueue = new LinkedList<>();
    private static ArrayDeque<Card> deck = new ArrayDeque<>();

    /**
     * Entry point for the application. Loads saved player data, initializes the
     * shuffled card deck, and runs the interactive console menu loop.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        loadPlayers();
        buildAndShuffleDeck();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== High-Roller Casino Lounge ===");
            System.out.println("1. Register Player");
            System.out.println("2. Look Up Player");
            System.out.println("3. Join Cashier Bonus Line");
            System.out.println("4. Process Next Bonus");
            System.out.println("5. Play Blackjack");
            System.out.println("6. View Chip Leaderboard");
            System.out.println("7. Save & Exit");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                System.out.print("Enter username: ");
                String name = scanner.nextLine().trim();
                if (name.isEmpty()) {
                    System.out.println("Username cannot be empty.");
                } else {
                    registerPlayer(name, 500);
                }
            } else if (choice.equals("2")) {
                System.out.print("Enter username: ");
                String name = scanner.nextLine().trim();
                Player p = findPlayer(name);
                if (p != null) {
                    System.out.println(p);
                } else {
                    System.out.println("Player not found.");
                }
            } else if (choice.equals("3")) {
                System.out.print("Enter username to join line: ");
                Player p = findPlayer(scanner.nextLine().trim());
                if (p != null) {
                    joinBonusLine(p);
                } else {
                    System.out.println("Player not found.");
                }
            } else if (choice.equals("4")) {
                processNextBonus();
            } else if (choice.equals("5")) {
                System.out.print("Enter username: ");
                Player p = findPlayer(scanner.nextLine().trim());
                if (p == null) {
                    System.out.println("Player not found.");
                } else if (p.getChips() <= 0) {
                    System.out.println("You have 0 chips! Claim a bonus first.");
                } else {
                    System.out.print("Enter bet amount (Chips: " + p.getChips() + "): ");
                    try {
                        int bet = Integer.parseInt(scanner.nextLine().trim());
                        if (bet <= 0 || bet > p.getChips()) {
                            System.out.println("Invalid bet amount.");
                        } else {
                            playBlackjack(p, bet, scanner);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid whole number.");
                    }
                }
            } else if (choice.equals("6")) {
                printLeaderboard();
            } else if (choice.equals("7")) {
                savePlayers();
                System.out.println("Saved. Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

    /**
     * Registers a new player if the username is not already taken and stores
     * the player in both the master list and lookup map.
     *
     * @param username   the unique username for the new player
     * @param startChips the starting chip balance
     */
    public static void registerPlayer(String username, int startChips) {
        if (playerMap.containsKey(username)) {
            System.out.println("Username already taken.");
            return;
        }
        Player p = new Player(username, startChips);
        allPlayers.add(p);
        playerMap.put(username, p);
        System.out.println("Registered: " + p);
    }

    /**
     * Looks up a player by username using the player HashMap.
     *
     * @param username the username to search for
     * @return the matching Player object, or null if not found
     */
    public static Player findPlayer(String username) {
        return playerMap.get(username);
    }

    /**
     * Adds a player to the back of the FIFO cashier bonus queue.
     *
     * @param p the Player joining the bonus queue
     */
    public static void joinBonusLine(Player p) {
        bonusQueue.offer(p);
        System.out.println(p.getUsername() + " joined the bonus line.");
    }

    /**
     * Removes the player at the front of the bonus queue and awards 100 chips.
     * Displays a message if the queue is empty.
     */
    public static void processNextBonus() {
        Player next = bonusQueue.poll();
        if (next == null) {
            System.out.println("The bonus line is empty.");
        } else {
            next.adjustChips(100);
            System.out.println(next.getUsername() + " received 100 bonus chips! New balance: " + next.getChips());
        }
    }

    /**
     * Creates a standard 52-card deck, shuffles it, and pushes all cards onto
     * the LIFO deck stack.
     */
    public static void buildAndShuffleDeck() {
        String[] suits = {"Hearts", "Diamonds", "Clubs", "Spades"};
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "Jack", "Queen", "King", "Ace"};
        int[] values = {2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 11};

        ArrayList<Card> tempList = new ArrayList<>();
        for (String suit : suits) {
            for (int i = 0; i < ranks.length; i++) {
                tempList.add(new Card(suit, ranks[i], values[i]));
            }
        }

        Collections.shuffle(tempList);
        deck.clear();
        for (Card c : tempList) {
            deck.push(c);
        }
    }

    /**
     * Runs a single round of Blackjack for the specified player, popping cards
     * from the LIFO deck stack and updating the player's chips and wins.
     *
     * @param p       the Player playing the round
     * @param bet     the chip amount wagered
     * @param scanner the Scanner used to read hit/stand choices
     */
    public static void playBlackjack(Player p, int bet, Scanner scanner) {
        if (deck.size() < 10) {
            buildAndShuffleDeck();
        }

        ArrayList<Card> playerHand = new ArrayList<>();
        ArrayList<Card> dealerHand = new ArrayList<>();

        playerHand.add(deck.pop());
        dealerHand.add(deck.pop());
        playerHand.add(deck.pop());
        dealerHand.add(deck.pop());

        while (true) {
            int playerTotal = getHandTotal(playerHand);
            System.out.println("\nYour hand: " + playerHand + " (Total: " + playerTotal + ")");
            System.out.println("Dealer shows: " + dealerHand.get(0));

            if (playerTotal > 21) {
                System.out.println("Bust! You lose " + bet + " chips.");
                p.adjustChips(-bet);
                return;
            }

            System.out.print("1. Hit  2. Stand: ");
            String move = scanner.nextLine().trim();
            if (move.equals("1")) {
                playerHand.add(deck.pop());
            } else {
                break;
            }
        }

        int playerTotal = getHandTotal(playerHand);
        int dealerTotal = getHandTotal(dealerHand);
        while (dealerTotal < 17) {
            dealerHand.add(deck.pop());
            dealerTotal = getHandTotal(dealerHand);
        }

        System.out.println("Dealer hand: " + dealerHand + " (Total: " + dealerTotal + ")");

        if (dealerTotal > 21 || playerTotal > dealerTotal) {
            System.out.println("You win " + bet + " chips!");
            p.adjustChips(bet);
            p.recordWin();
        } else if (playerTotal < dealerTotal) {
            System.out.println("Dealer wins! You lose " + bet + " chips.");
            p.adjustChips(-bet);
        } else {
            System.out.println("Tie! Your bet is returned.");
        }
    }

    /**
     * Calculates the total Blackjack point value of a hand, automatically
     * reducing Aces from 11 to 1 if the total exceeds 21.
     *
     * @param hand the list of Card objects in the hand
     * @return the optimal Blackjack score for the hand
     */
    public static int getHandTotal(ArrayList<Card> hand) {
        int total = 0;
        int aces = 0;
        for (Card c : hand) {
            total += c.getBlackjackValue();
            if (c.getBlackjackValue() == 11) {
                aces++;
            }
        }
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }
        return total;
    }

    /**
     * Sorts a list of Player objects in place using insertion sort and
     * Player's Comparable implementation (highest chips first).
     *
     * @param list the ArrayList of Player objects to sort
     */
    public static void insertionSort(ArrayList<Player> list) {
        for (int i = 1; i < list.size(); i++) {
            Player key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).compareTo(key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    /**
     * Sorts all registered players by chip balance and prints the numbered leaderboard.
     */
    public static void printLeaderboard() {
        if (allPlayers.isEmpty()) {
            System.out.println("No players registered yet.");
            return;
        }
        insertionSort(allPlayers);
        System.out.println("\n--- Chip Leaderboard ---");
        for (int i = 0; i < allPlayers.size(); i++) {
            System.out.println((i + 1) + ". " + allPlayers.get(i));
        }
    }

    /**
     * Saves all registered players and their chip/win records to players.txt.
     */
    public static void savePlayers() {
        try (PrintWriter out = new PrintWriter("players.txt")) {
            for (Player p : allPlayers) {
                out.println(p.getUsername() + "," + p.getChips() + "," + p.getWins());
            }
        } catch (Exception e) {
            System.out.println("Could not save players.");
        }
    }

    /**
     * Loads previously saved players from players.txt into the list and map on startup.
     */
    public static void loadPlayers() {
        File file = new File("players.txt");
        if (!file.exists()) {
            return;
        }

        try (Scanner fileIn = new Scanner(file)) {
            while (fileIn.hasNextLine()) {
                String[] parts = fileIn.nextLine().split(",");
                if (parts.length == 3) {
                    Player p = new Player(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    allPlayers.add(p);
                    playerMap.put(p.getUsername(), p);
                }
            }
        } catch (Exception e) {
            System.out.println("Could not load players.");
        }
    }
}
