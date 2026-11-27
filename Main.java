import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Main {
    private static ArrayList<Player> allPlayers = new ArrayList<>();
    private static HashMap<String, Player> playerMap = new HashMap<>();

    public static void main(String[] args) {
        loadPlayers();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Register Player");
            System.out.println("2. Look Up Player");
            System.out.println("3. Save & Exit");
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
                System.out.println(p != null ? p : "Player not found.");
            } else if (choice.equals("3")) {
                savePlayers();
                System.out.println("Saved. Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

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