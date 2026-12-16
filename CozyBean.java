import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class CozyBean {

    // 1. TOOLS (used for reading input and making random numbers)
    
    static Scanner input = new Scanner(System.in);
    static Random random = new Random();

    // 2. GAME DATA

    static final int MAX_LEVEL = 5;   // the game ends after level 5

    // The menu. itemNames[0] costs itemPrices[0], and so on.
    static String[] itemNames  = {"Coffee", "Tea", "Croissant", "Muffin", "Latte", "Sandwich", "Cake"};
    static int[]    itemPrices = {30, 25, 40, 45, 60, 70, 80};

    // Random customer names
    static String[] customerNames = {"Anna", "Ben", "Carla", "Dave", "Ella", "Finn", "Gina", "Hugo", "Ivy", "Jake"};

    // A Customer has a name and an order (a list of menu item numbers)
    static class Customer {
        String name;
        int[] order;

        Customer(String name, int[] order) {
            this.name = name;
            this.order = order;
        }
    }

    // The line of customers. The customer at position 0 is the FRONT of the line.
    static ArrayList<Customer> queue = new ArrayList<>();

    // 3. GAME STATE (these change while you play)
    
    static int level;          // current level (1 to 5)
    static int money;          // total money earned
    static int levelSales;     // sales earned in the current level
    static boolean quitGame;   // becomes true if the player quits in the middle

    
    // 4. MAIN METHOD - the game starts here
  
    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            System.out.println("\n=============================");
            System.out.println("        THE COZY BEAN");
            System.out.println("=============================");
            System.out.println("1. Start Game");
            System.out.println("2. View Instructions");
            System.out.println("3. Exit Game");
            System.out.print("Choose: ");

            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                playGame();
            } else if (choice.equals("2")) {
                showInstructions();
            } else if (choice.equals("3")) {
                System.out.println("Thanks for playing The Cozy Bean!");
                running = false;
            } else {
                System.out.println("Invalid choice. Please type 1, 2, or 3.");
            }
        }
    }
   
    // 5. INSTRUCTIONS
    
    static void showInstructions() {
        System.out.println("\n--- HOW TO PLAY ---");
        System.out.println("1. You are the manager of a cozy cafe.");
        System.out.println("2. Customers wait in a line. Serve the FIRST customer first.");
        System.out.println("3. Type the menu numbers of the items they ordered.");
        System.out.println("   Example: if the order is Coffee and Croissant, type: 1 3");
        System.out.println("4. If you pick the wrong items, you can try again.");
        System.out.println("5. Each completed order earns money.");
        System.out.println("6. Reach the sales target to finish the level.");
        System.out.println("7. Finish all " + MAX_LEVEL + " levels to win the game!");
        System.out.println("8. Ingredients are unlimited, so no need to restock.");
    }
    
    // 6. PLAY GAME - goes through level 1 up to level 5
    
    static void playGame() {
        // Start a fresh game
        level = 1;
        money = 0;
        quitGame = false;

        // Keep playing levels until we pass level 5 (or the player quits)
        while (level <= MAX_LEVEL && !quitGame) {
            playLevel();

            if (!quitGame) {
                System.out.println("\n*** LEVEL " + level + " COMPLETE! ***");
                level++;   // go to the next level
            }
        }

        // If the player did not quit, they finished all the levels
        if (!quitGame) {
            showEnding();
        }
    }
    
    // 7. PLAY ONE LEVEL
    
    static void playLevel() {
        levelSales = 0;      // sales start at 0 for every level
        queue.clear();       // empty the line
        fillQueue();         // customers arrive

        System.out.println("\n**** LEVEL " + level + " ****");
        System.out.println("Sales target: P" + getSalesTarget());

        // Tell the player when a new menu item is unlocked
        if (level > 1) {
            int newItem = getAvailableItems() - 1;
            System.out.println("New menu item unlocked: " + itemNames[newItem] + "!");
        }

        // Keep serving customers until the sales target is reached
        while (levelSales < getSalesTarget() && !quitGame) {
            showCafe();
            serveCustomer();
        }
    }
    
    // 8. SHOW THE CAFE SCREEN
    
    static void showCafe() {
        System.out.println("\n=============== CAFE ===============");
        System.out.println("Level: " + level + " / " + MAX_LEVEL);
        System.out.println("Money: P" + money);
        System.out.println("Sales: P" + levelSales + " / P" + getSalesTarget());

        // Show only the menu items that are unlocked
        System.out.println("\n--- MENU ---");
        for (int i = 0; i < getAvailableItems(); i++) {
            System.out.println((i + 1) + ". " + itemNames[i] + " (P" + itemPrices[i] + ")");
        }

        // Show the line of customers
        System.out.println("\n--- CUSTOMER QUEUE ---");
        for (int i = 0; i < queue.size(); i++) {
            System.out.println((i + 1) + ". " + queue.get(i).name);
        }

        // Show the order of the customer at the front
        Customer current = queue.get(0);
        System.out.println("\nNow serving: " + current.name);
        System.out.println("Order: " + orderToText(current.order));
        System.out.println("\n(Type 0 to Quit Game)");
        System.out.println("====================================");
    }

    // Turns an order like {0, 2} into the text "Coffee, Croissant"
    static String orderToText(int[] order) {
        String text = "";
        for (int i = 0; i < order.length; i++) {
            text = text + itemNames[order[i]];
            if (i < order.length - 1) {
                text = text + ", ";
            }
        }
        return text;
    }
    
    // 9. SERVE THE CUSTOMER AT THE FRONT OF THE LINE
    
    static void serveCustomer() {
        Customer current = queue.get(0);

        System.out.print("Type the item numbers (example: 1 3), or 0 to Quit Game: ");
        String line = input.nextLine().trim();

        // Player wants to quit the game
        if (line.equals("0")) {
            System.out.print("Are you sure you want to quit the game? (Y/N): ");
            String answer = input.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                quitGame = true;   // this stops the level loop and the game loop
                System.out.println("You closed the cafe. Returning to the main menu...");
            } else {
                System.out.println("Okay, back to work!");
            }
            return;
        }

        // Split the text "1 3" into pieces: "1" and "3"
        String[] pieces = line.split("\\s+");
        int[] chosen = new int[pieces.length];

        // Convert each piece into a number
        try {
            for (int i = 0; i < pieces.length; i++) {
                int number = Integer.parseInt(pieces[i]);

                // Check that the number is a real menu item
                if (number < 1 || number > getAvailableItems()) {
                    System.out.println("[!] " + number + " is not on the menu. Try again.");
                    return;
                }
                chosen[i] = number - 1;   // menu numbers start at 1, but arrays start at 0
            }
        } catch (NumberFormatException e) {
            // This happens when the player types letters instead of numbers
            System.out.println("[!] Please type numbers only. Try again.");
            return;
        }

        // Sort both lists so the order of typing does not matter
        int[] correctOrder = current.order.clone();
        Arrays.sort(chosen);
        Arrays.sort(correctOrder);

        if (Arrays.equals(chosen, correctOrder)) {
            // Correct! Add up the price of every item
            int earned = 0;
            for (int i = 0; i < current.order.length; i++) {
                earned = earned + itemPrices[current.order[i]];
            }

            money = money + earned;
            levelSales = levelSales + earned;

            System.out.println("[+] Correct! " + current.name + " paid P" + earned + ". Thank you!");

            queue.remove(0);   // the customer leaves
            fillQueue();       // new customers arrive
        } else {
            System.out.println("[!] Wrong items! That is not " + current.name + "'s order. Try again.");
        }
    }

    // 10. CUSTOMER QUEUE

    // Adds new customers until the line is full
    static void fillQueue() {
        while (queue.size() < getQueueLimit()) {
            queue.add(createCustomer());
        }
    }

    // Makes one customer with a random name and a random order
    static Customer createCustomer() {
        String name = customerNames[random.nextInt(customerNames.length)];

        // Number of items in the order: from 1 up to the max for this level
        int howMany = 1 + random.nextInt(getMaxItemsPerOrder());
        int[] order = new int[howMany];

        // Pick random items from the unlocked menu
        for (int i = 0; i < howMany; i++) {
            order[i] = random.nextInt(getAvailableItems());
        }

        return new Customer(name, order);
    }

    
    // 11. LEVEL RULES - the game gets harder as the level goes up
    

    // Sales needed to finish the level: L1=150, L2=200, L3=250, L4=300, L5=350
    static int getSalesTarget() {
        return 100 + level * 50;
    }

    // How many customers wait in line: L1=3, L2=4, ... L5=7
    static int getQueueLimit() {
        return 2 + level;
    }

    // Most items one customer can order: L1=2, L2=3, L3=4, then stays at 4
    static int getMaxItemsPerOrder() {
        if (level + 1 > 4) {
            return 4;
        }
        return level + 1;
    }

    // How many menu items are unlocked: L1=3, L2=4, ... L5=7
    static int getAvailableItems() {
        return 2 + level;
    }

    // 12. ENDING
    
    static void showEnding() {
        System.out.println("\n=============================");
        System.out.println("      CONGRATULATIONS!");
        System.out.println("=============================");
        System.out.println("You finished all " + MAX_LEVEL + " levels of The Cozy Bean!");
        System.out.println("Total money earned: P" + money);
        System.out.println("Thank you for running the cafe!");
    }
}
