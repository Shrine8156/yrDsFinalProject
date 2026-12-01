import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Scanner;

public class Main {
    private static ArrayList<Player> allPlayers = new ArrayList<>();
    private static HashMap<String, Player> playerMap = new HashMap<>();
    private static LinkedList<Player> bonusQueue = new LinkedList<>();
    private static ArrayDeque<Card> deck = new ArrayDeque<>();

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
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Enter username: ");
                String name = scanner.nextLine().trim();
                registerPlayer(name, 500);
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
                    int bet = Integer.parseInt(scanner.nextLine().trim());
                    if (bet <= 0 || bet > p.getChips()) {
                        System.out.println("Invalid bet amount.");
                    } else {
                        playBlackjack(p, bet, scanner);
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

    // --- Feature 1: Register & Look Up ---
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

    public static Player findPlayer(String username) {
        return playerMap.get(username);
    }

    // --- Feature 2: Cashier Bonus Line (FIFO Queue) ---
    public static void joinBonusLine(Player p) {
        bonusQueue.offer(p);
        System.out.println(p.getUsername() + " joined the bonus line.");
    }

    public static void processNextBonus() {
        Player next = bonusQueue.poll();
        if (next == null) {
            System.out.println("The bonus line is empty.");
        } else {
            next.adjustChips(100);
            System.out.println(next.getUsername() + " received 100 bonus chips! New balance: " + next.getChips());
        }
    }

    // --- Feature 3: Blackjack (LIFO Deck Stack) ---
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
            deck.push(c); // Push onto LIFO stack
        }
    }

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

        // Player turn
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

        // Dealer turn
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
            total -= 10; // Count Ace as 1 instead of 11
            aces--;
        }
        return total;
    }

    // --- Feature 4: Leaderboard (Custom Insertion Sort) ---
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

    // --- Save & Load ---
    public static void savePlayers() {
        try (PrintWriter out = new PrintWriter("players.txt")) {
            for (Player p : allPlayers) {
                out.println(p.getUsername() + "," + p.getChips() + "," + p.getWins());
            }
        } catch (Exception e) {
            System.out.println("Could not save players.");
        }
    }

    public static void loadPlayers() {
        File file = new File("players.txt");
        if (!file.exists()) return;

        try (Scanner fileIn = new Scanner(file)) {
            while (fileIn.hasNextLine()) {
                String[] parts = fileIn.nextLine().split(",");
                Player p = new Player(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                allPlayers.add(p);
                playerMap.put(p.getUsername(), p);
            }
        } catch (Exception e) {
            System.out.println("Could not load players.");
        }
    }
}