# High-Roller Casino Lounge

A console-based Java casino application where players can register accounts, claim daily chip bonuses from a cashier line, play rounds of Blackjack, and view a ranked chip leaderboard. Player profiles and balances automatically save to a local file between sessions.

## Prerequisites
- Java Development Kit (JDK) 17 or newer

## How to Build, Test, and Run
Open a terminal in the root folder of this repository and use the included Gradle wrapper:

- **Run the application (Windows):** `.\gradlew.bat run`
- **Run the application (Mac/Linux):** `./gradlew run`
- **Run JUnit 5 tests (Windows):** `.\gradlew.bat test`
- **Run JUnit 5 tests (Mac/Linux):** `./gradlew test`

## How to Use Each Feature
When you start the program, enter a number (`1`–`7`) from the main menu:

1. **Register Player (`1`):** Enter a unique username to create a new profile starting with **500 chips** and **0 wins**.
2. **Look Up Player (`2`):** Enter an existing username to display their current chip balance and win count.
3. **Join Cashier Bonus Line (`3`):** Enter a registered username to add that player to the back of the First-In, First-Out (FIFO) bonus queue.
4. **Process Next Bonus (`4`):** Serves the player at the front of the bonus line and awards them **100 bonus chips**.
5. **Play Blackjack (`5`):** Enter your username and a valid chip wager. Cards are dealt from a shuffled 52-card deck stack. Enter `1` to **Hit** (draw another card) or `2` to **Stand** (end your turn and let the dealer draw until reaching at least 17). Aces automatically count as `11` or `1` to prevent busting.
6. **View Chip Leaderboard (`6`):** Sorts all registered players from highest to lowest chip balance using a custom insertion sort and displays the rankings.
7. **Save & Exit (`7`):** Saves all player usernames, chip balances, and win totals to `players.txt` and exits the program. Saved players are automatically reloaded on the next startup.

## Data Structures Used
- **List (`ArrayList<Player>`):** Stores all registered players in order and is passed into the leaderboard sort.
- **Map (`HashMap<String, Player>`):** Provides instant player lookup by username.
- **Queue (`LinkedList<Player>`):** Implements a FIFO cashier line (`offer`/`poll`) for claiming daily chip bonuses.
- **Stack (`ArrayDeque<Card>`):** Models a shuffled deck of cards (`push`/`pop`) dealt top-down during Blackjack.
- **Custom Objects (`Player` & `Card`):** Model player accounts and playing cards with custom behavior (`adjustChips`, `recordWin`, `getBlackjackValue`).
- **Custom Sort (`insertionSort` + `Comparable`):** Sorts `Player` objects by descending chip count and ascending username.
