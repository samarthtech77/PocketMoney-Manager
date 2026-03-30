import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

// Simple custom class to hold our expense data
class Expense {
    String date;
    String category;
    double amount;
    String description;

    public Expense(String date, String category, double amount, String description) {
        this.date = date;
        this.category = category;
        this.amount = amount;
        this.description = description;
    }

    // formatting the output so it looks nice in the console
    @Override
    public String toString() {
        return String.format("%-12s | %-12s | ₹%-6.2f | %s", date, category, amount, description);
    }

    // used for saving to the text file easily
    public String toFileFormat() {
        return date + "," + category + "," + amount + "," + description;
    }
}

public class PocketMoneyTracker {
    private static ArrayList<Expense> expenses = new ArrayList<>();
    private static final String FILE_NAME = "expenses.txt";

    public static void main(String[] args) {
        loadDataFromFile(); // load previous data when app starts
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=====================================");
        System.out.println("   Welcome to PocketMoney Manager!   ");
        System.out.println("=====================================");

        while (running) {
            System.out.println("\nWhat do you want to do?");
            System.out.println("1. Add an expense");
            System.out.println("2. View all expenses");
            System.out.println("3. Show total spent");
            System.out.println("4. Exit");
            System.out.print("Enter your choice (1-4): ");

            String choice = scanner.nextLine();

            // Simple switch-like logic using if-else for simplicity
            if (choice.equals("1")) {
                addExpense(scanner);
            } else if (choice.equals("2")) {
                viewExpenses();
            } else if (choice.equals("3")) {
                showTotalSpent();
            } else if (choice.equals("4")) {
                System.out.println("Saving your data... Bye!");
                saveDataToFile();
                running = false;
            } else {
                System.out.println("Oops, that's not a valid option. Try again.");
            }
        }
        scanner.close();
    }

    private static void addExpense(Scanner scanner) {
        try {
            System.out.print("Enter date (e.g., 12-Oct): ");
            String date = scanner.nextLine();

            System.out.print("Category (Food/Travel/Study/Other): ");
            String category = scanner.nextLine();

            System.out.print("Amount spent: ₹");
            double amount = Double.parseDouble(scanner.nextLine());

            System.out.print("Short description (e.g., 'Pizza with friends'): ");
            String desc = scanner.nextLine();

            Expense exp = new Expense(date, category, amount, desc);
            expenses.add(exp);
            System.out.println("Awesome, expense added.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number for the amount!");
        }
    }

    private static void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses logged yet. You're doing great saving money!");
            return;
        }

        System.out.println("\n--- Your Expense History ---");
        System.out.println(String.format("%-12s | %-12s | %-7s | %s", "Date", "Category", "Amount", "Description"));
        System.out.println("---------------------------------------------------------");
        for (Expense exp : expenses) {
            System.out.println(exp.toString());
        }
    }

    private static void showTotalSpent() {
        double total = 0;
        // simple loop to sum it up
        for (Expense exp : expenses) {
            total += exp.amount;
        }
        System.out.println("\n-> Total spent so far: ₹" + String.format("%.2f", total));
    }

    private static void loadDataFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            // first time running, file doesn't exist yet
            return;
        }

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                // Basic validation to ensure we don't crash on bad lines
                if (parts.length == 4) {
                    Expense exp = new Expense(parts[0], parts[1], Double.parseDouble(parts[2]), parts[3]);
                    expenses.add(exp);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not load previous data.");
        } catch (Exception e) {
            // catch-all if someone messes with the text file formatting manually
            System.out.println("Something went wrong loading the file.");
        }
    }

    private static void saveDataToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Expense exp : expenses) {
                writer.println(exp.toFileFormat());
            }
        } catch (IOException e) {
            System.out.println("Uh oh, failed to save data to file!");
        }
    }
}
