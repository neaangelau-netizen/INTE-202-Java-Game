import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class TheCozyBean {
    
    static Scanner input = new Scanner(System.in);
    static Random random = new Random();

    // 2. GAME DATA

    static final int MAX_LEVEL = 8; 
    static String[] itemNames  = {"Kape Barako", "Caramel Macchiato", "Croissant", "Grilled Cheese", "Spanish Latte", "Iced Americano", "Cinnamon Roll", "Espresso", "Matcha", "Cappucino"};
    static int[]    itemPrices = {30, 25, 40, 45, 60, 70, 80, 85, 95, 110};
    static String[] customerNames = {"Angela", "Balmond", "Alice", "Johnson", "Nana", "Zilong", "Chou", "Layla", "Gusion", "Fanny"};

    static class Customer {
        String name;
        int[] order;

        Customer(String name, int[] order) {
            this.name = name;
            this.order = order;
        }
    }

    static ArrayList<Customer> queue = new ArrayList<>();

    // 3. GAME STATE
    
    static int level;          
    static int money;          
    static int levelSales;     
    static boolean quitGame;   

    
   // 4. MAIN METHOD
  
    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            System.out.println("\n=============================");
            System.out.println("        THE COZY BEAN");
            System.out.println("=============================");
            System.out.println("1. Start Game");
            System.out.println("2. Instructions");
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
        System.out.println("1. Serve customers. Accept and fulfill customer orders.");
        System.out.println("2. Earn money. Complete the required target sales to finish each level");
        System.out.println("3. Reach your target level sales. Earn money from every successful sales.");
    }
    
    // 6. PLAY GAME 
    
    static void playGame() {
        // Start a fresh game
        level = 1;
        money = 0;
        quitGame = false;

        while (level <= MAX_LEVEL && !quitGame) {
            playLevel();

            if (!quitGame) {
                System.out.println("\n*** LEVEL " + level + " COMPLETE! ***");
                level++;   
            }
        }

        if (!quitGame) {
            showEnding();
        }
    }
    
    // 7. PLAY ONE LEVEL
    
    static void playLevel() {
        levelSales = 0;      
        queue.clear();       
        fillQueue();         

        System.out.println("\n**** LEVEL " + level + " ****");
        System.out.println("Sales target: " + getSalesTarget());

        if (level > 1) {
            int newItem = getAvailableItems() - 1;
            System.out.println("New menu item unlocked: " + itemNames[newItem] + "!");
        }

        while (levelSales < getSalesTarget() && !quitGame) {
            showCafe();
            serveCustomer();
        }
    }
    
    // 8. SHOW THE CAFE SCREEN
    
    static void showCafe() {
        System.out.println("\n=============== CAFE ===============");
        System.out.println("Level: " + level + " / " + MAX_LEVEL);
        System.out.println("Money: " + money);
        System.out.println("Sales: " + levelSales + " / " + getSalesTarget());

        System.out.println("\n--- MENU ---");
        for (int i = 0; i < getAvailableItems(); i++) {
            System.out.println((i + 1) + ". " + itemNames[i] + " (" + itemPrices[i] + ")");
        }

        System.out.println("\n--- CUSTOMER QUEUE ---");
        for (int i = 0; i < queue.size(); i++) {
            System.out.println((i + 1) + ". " + queue.get(i).name);
        }

        Customer current = queue.get(0);
        System.out.println("\nNow serving: " + current.name);
        System.out.println("Order: " + orderToText(current.order));
        System.out.println("\n(Type 0 to Quit Game)");
        System.out.println("====================================");
    }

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

        if (line.equals("0")) {
            System.out.print("Are you sure you want to quit the game? (Y/N): ");
            String answer = input.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                quitGame = true;   
                System.out.println("You closed the cafe. Returning to the main menu...");
            } else {
                System.out.println("Okay, back to work!");
            }
            return;
        }

        // Split the text "1 3" into pieces: "1" and "3"
        String[] pieces = line.split("\\s+");
        int[] chosen = new int[pieces.length];

        try {
            for (int i = 0; i < pieces.length; i++) {
                int number = Integer.parseInt(pieces[i]);

                if (number < 1 || number > getAvailableItems()) {
                    System.out.println("[!] " + number + " is not on the menu. Try again.");
                    return;
                }
                chosen[i] = number - 1;   
            }
        } catch (NumberFormatException e) {
            System.out.println("[!] Please type numbers only. Try again.");
            return;
        }

        int[] correctOrder = current.order.clone();
        Arrays.sort(chosen);
        Arrays.sort(correctOrder);

        if (Arrays.equals(chosen, correctOrder)) {
            int earned = 0;
            for (int i = 0; i < current.order.length; i++) {
                earned = earned + itemPrices[current.order[i]];
            }

            money = money + earned;
            levelSales = levelSales + earned;

            System.out.println("[+] Correct! " + current.name + " paid " + earned + ". Thank you!");

            queue.remove(0);   
            fillQueue();       
        } else {
            System.out.println("[!] Wrong items! That is not " + current.name + "'s order. Try again.");
        }
    }

    // 10. CUSTOMER QUEUE

    static void fillQueue() {
        while (queue.size() < getQueueLimit()) {
            queue.add(createCustomer());
        }
    }

    static Customer createCustomer() {
        String name = customerNames[random.nextInt(customerNames.length)];

        int howMany = 1 + random.nextInt(getMaxItemsPerOrder());
        int[] order = new int[howMany];

        for (int i = 0; i < howMany; i++) {
            order[i] = random.nextInt(getAvailableItems());
        }

        return new Customer(name, order);
    }

    
    // 11. LEVEL RULES
    
    static int getSalesTarget() {
        return 100 + level * 50;
    }

    static int getQueueLimit() {
        return Math.min(2 + level, 7);
    }

    static int getMaxItemsPerOrder() {
        if (level + 1 > 4) {
            return 4;
        }
        return level + 1;
    }

    static int getAvailableItems() {
        return 2 + level;
    }

    // 12. ENDING
    
    static void showEnding() {
        System.out.println("\n=============================");
        System.out.println("      CONGRATULATIONS!");
        System.out.println("=============================");
        System.out.println("You finished all " + MAX_LEVEL + " levels of The Cozy Bean!");
        System.out.println("Total money earned: " + money);
        System.out.println("Thank you for running the cafe!");
    }
}
