import model.Account;
import model.Subscription;
import model.Subscription.BillingCycle;
import model.Transaction;
import model.Transaction.Category;
import util.ReportGenerator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * +-----------------------------------------------------------+
 * |     PERSONAL BUDGET & SUBSCRIPTION ANALYZER               |
 * |                                                           |
 * |  A console-based budget management tool that helps users  |
 * |  track income, one-time expenses, and recurring           |
 * |  subscriptions. Generates warnings when spending exceeds  |
 * |  healthy thresholds and provides actionable insights.     |
 * |                                                           |
 * |  Java Concepts Demonstrated:                              |
 * |  - OOP  -- Account, Transaction, Subscription classes     |
 * |  - Inheritance -- Subscription extends Transaction        |
 * |  - Enums -- Category, BillingCycle                        |
 * |  - Collections -- ArrayList, HashMap, Streams             |
 * |  - Control Flow -- Menu-driven logic, threshold checks    |
 * +-----------------------------------------------------------+
 */
public class BudgetAnalyzerApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static Account account;

    public static void main(String[] args) {
        printWelcomeBanner();
        setupAccount();
        mainMenuLoop();
        System.out.println("\n  Thank you for using Budget Analyzer. Stay financially healthy!\n");
        scanner.close();
    }

    // ===========================================================
    //  SETUP
    // ===========================================================

    private static void setupAccount() {
        System.out.print("\n  Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "User";

        double income = readPositiveDouble("  Enter your monthly income (Rs.): ");

        account = new Account(name, income);
        System.out.printf("%n  [OK] Account created for %s with monthly income Rs.%,.2f%n", name, income);
    }

    // ===========================================================
    //  MAIN MENU
    // ===========================================================

    private static void mainMenuLoop() {
        boolean running = true;

        while (running) {
            System.out.println("\n  +======================================+");
            System.out.println("  |        MAIN MENU                     |");
            System.out.println("  +======================================+");
            System.out.println("  |  1.  Add One-Time Expense            |");
            System.out.println("  |  2.  Add Subscription                |");
            System.out.println("  |  3.  View All Transactions           |");
            System.out.println("  |  4.  View All Subscriptions          |");
            System.out.println("  |  5.  Cancel/Reactivate Subscription  |");
            System.out.println("  |  6.  Remove Transaction              |");
            System.out.println("  |  7.  Remove Subscription             |");
            System.out.println("  |  8.  Update Monthly Income           |");
            System.out.println("  |  9.  Generate Full Budget Report     |");
            System.out.println("  |  10. Load Sample Data (Demo)         |");
            System.out.println("  |  0.  Exit                            |");
            System.out.println("  +======================================+");

            int choice = readInt("  Enter your choice: ");

            switch (choice) {
                case 1:
                    addTransaction();
                    break;
                case 2:
                    addSubscription();
                    break;
                case 3:
                    ReportGenerator.printTransactionList(account);
                    break;
                case 4:
                    ReportGenerator.printSubscriptionReport(account);
                    break;
                case 5:
                    toggleSubscription();
                    break;
                case 6:
                    removeTransaction();
                    break;
                case 7:
                    removeSubscription();
                    break;
                case 8:
                    updateIncome();
                    break;
                case 9:
                    ReportGenerator.printFullReport(account);
                    break;
                case 10:
                    loadSampleData();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("  [X] Invalid choice. Please try again.");
            }
        }
    }

    // ===========================================================
    //  MENU ACTIONS
    // ===========================================================

    private static void addTransaction() {
        System.out.println("\n  -- Add One-Time Expense --");

        System.out.print("  Description: ");
        String desc = scanner.nextLine().trim();
        if (desc.isEmpty()) {
            System.out.println("  [X] Description cannot be empty.");
            return;
        }

        double amount = readPositiveDouble("  Amount (Rs.): ");
        Category category = selectCategory();
        LocalDate date = readDate("  Date (dd-MM-yyyy) or press Enter for today: ");

        Transaction t = new Transaction(desc, amount, category, date);
        account.addTransaction(t);
        System.out.println("  [OK] Transaction added successfully!");
    }

    private static void addSubscription() {
        System.out.println("\n  -- Add Subscription --");

        System.out.print("  Subscription name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("  [X] Name cannot be empty.");
            return;
        }

        System.out.print("  Service provider: ");
        String provider = scanner.nextLine().trim();
        if (provider.isEmpty()) provider = "Unknown";

        double amount = readPositiveDouble("  Billing amount (Rs.): ");
        Category category = selectCategory();
        BillingCycle cycle = selectBillingCycle();
        LocalDate startDate = readDate("  Start date (dd-MM-yyyy) or press Enter for today: ");

        Subscription s = new Subscription(name, amount, category, startDate, provider, cycle);
        account.addSubscription(s);

        System.out.printf("  [OK] Subscription added! Monthly equivalent: Rs.%,.2f%n", s.getMonthlyEquivalent());
    }

    private static void toggleSubscription() {
        if (account.getSubscriptions().isEmpty()) {
            System.out.println("  No subscriptions to modify.");
            return;
        }

        ReportGenerator.printSubscriptionReport(account);

        int idx = readInt("\n  Enter subscription # to toggle: ") - 1;
        if (idx < 0 || idx >= account.getSubscriptions().size()) {
            System.out.println("  [X] Invalid subscription number.");
            return;
        }

        Subscription sub = account.getSubscriptions().get(idx);
        if (sub.isActive()) {
            account.cancelSubscription(idx);
            System.out.println("  [OK] \"" + sub.getDescription() + "\" has been cancelled.");
        } else {
            account.reactivateSubscription(idx);
            System.out.println("  [OK] \"" + sub.getDescription() + "\" has been reactivated.");
        }
    }

    private static void removeTransaction() {
        if (account.getTransactions().isEmpty()) {
            System.out.println("  No transactions to remove.");
            return;
        }

        ReportGenerator.printTransactionList(account);

        int idx = readInt("\n  Enter transaction # to remove: ") - 1;
        if (account.removeTransaction(idx)) {
            System.out.println("  [OK] Transaction removed.");
        } else {
            System.out.println("  [X] Invalid transaction number.");
        }
    }

    private static void removeSubscription() {
        if (account.getSubscriptions().isEmpty()) {
            System.out.println("  No subscriptions to remove.");
            return;
        }

        ReportGenerator.printSubscriptionReport(account);

        int idx = readInt("\n  Enter subscription # to remove: ") - 1;
        if (account.removeSubscription(idx)) {
            System.out.println("  [OK] Subscription removed.");
        } else {
            System.out.println("  [X] Invalid subscription number.");
        }
    }

    private static void updateIncome() {
        System.out.printf("  Current monthly income: Rs.%,.2f%n", account.getMonthlyIncome());
        double newIncome = readPositiveDouble("  Enter new monthly income (Rs.): ");
        account.setMonthlyIncome(newIncome);
        System.out.printf("  [OK] Monthly income updated to Rs.%,.2f%n", newIncome);
    }

    // ===========================================================
    //  SAMPLE DATA (for quick demo)
    // ===========================================================

    private static void loadSampleData() {
        // Clear existing data
        while (!account.getTransactions().isEmpty()) account.removeTransaction(0);
        while (!account.getSubscriptions().isEmpty()) account.removeSubscription(0);

        account.setMonthlyIncome(75000);

        // Subscriptions
        account.addSubscription(new Subscription("Netflix", 649, Category.ENTERTAINMENT,
                LocalDate.of(2025, 1, 15), "Netflix Inc.", BillingCycle.MONTHLY));
        account.addSubscription(new Subscription("Spotify Premium", 119, Category.ENTERTAINMENT,
                LocalDate.of(2025, 2, 1), "Spotify AB", BillingCycle.MONTHLY));
        account.addSubscription(new Subscription("Amazon Prime", 1499, Category.SHOPPING,
                LocalDate.of(2025, 3, 10), "Amazon", BillingCycle.YEARLY));
        account.addSubscription(new Subscription("Gym Membership", 2500, Category.HEALTH,
                LocalDate.of(2025, 1, 1), "Gold's Gym", BillingCycle.MONTHLY));
        account.addSubscription(new Subscription("ChatGPT Plus", 2000, Category.EDUCATION,
                LocalDate.of(2025, 4, 1), "OpenAI", BillingCycle.MONTHLY));
        account.addSubscription(new Subscription("iCloud Storage", 75, Category.PERSONAL,
                LocalDate.of(2025, 5, 20), "Apple Inc.", BillingCycle.MONTHLY));
        account.addSubscription(new Subscription("Disney+ Hotstar", 1499, Category.ENTERTAINMENT,
                LocalDate.of(2025, 6, 1), "Disney", BillingCycle.YEARLY));
        account.addSubscription(new Subscription("YouTube Premium", 149, Category.ENTERTAINMENT,
                LocalDate.of(2025, 3, 15), "Google", BillingCycle.MONTHLY));

        // One-time expenses
        account.addTransaction(new Transaction("Groceries", 8500, Category.FOOD, LocalDate.now()));
        account.addTransaction(new Transaction("Electricity Bill", 3200, Category.UTILITIES, LocalDate.now()));
        account.addTransaction(new Transaction("Internet Bill", 1100, Category.UTILITIES, LocalDate.now()));
        account.addTransaction(new Transaction("Fuel", 4500, Category.TRANSPORT, LocalDate.now()));
        account.addTransaction(new Transaction("Dining Out", 3000, Category.FOOD, LocalDate.now()));
        account.addTransaction(new Transaction("New Headphones", 2500, Category.SHOPPING, LocalDate.now()));
        account.addTransaction(new Transaction("Medicine", 800, Category.HEALTH, LocalDate.now()));
        account.addTransaction(new Transaction("Books", 1200, Category.EDUCATION, LocalDate.now()));
        account.addTransaction(new Transaction("Mobile Recharge", 699, Category.UTILITIES, LocalDate.now()));
        account.addTransaction(new Transaction("Haircut", 500, Category.PERSONAL, LocalDate.now()));

        System.out.println("\n  [OK] Sample data loaded! Income set to Rs.75,000.");
        System.out.println("    - 8 subscriptions added (including a mix of monthly/yearly)");
        System.out.println("    - 10 one-time expenses added");
        System.out.println("    Use option 9 to generate the full budget report.\n");
    }

    // ===========================================================
    //  INPUT HELPERS
    // ===========================================================

    private static Category selectCategory() {
        System.out.println("  Categories:");
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, categories[i].getDisplayName());
        }

        int choice = readInt("  Select category: ") - 1;
        if (choice >= 0 && choice < categories.length) {
            return categories[choice];
        }
        System.out.println("  Invalid choice. Defaulting to Miscellaneous.");
        return Category.MISC;
    }

    private static BillingCycle selectBillingCycle() {
        System.out.println("  Billing Cycle:");
        BillingCycle[] cycles = BillingCycle.values();
        for (int i = 0; i < cycles.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, cycles[i].getDisplayName());
        }

        int choice = readInt("  Select billing cycle: ") - 1;
        if (choice >= 0 && choice < cycles.length) {
            return cycles[choice];
        }
        System.out.println("  Invalid choice. Defaulting to Monthly.");
        return BillingCycle.MONTHLY;
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) return value;
                System.out.println("  [X] Value must be positive.");
            } catch (NumberFormatException e) {
                System.out.println("  [X] Invalid number. Please try again.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("  [X] Invalid number. Please try again.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return LocalDate.now();
        try {
            return LocalDate.parse(input, DATE_FMT);
        } catch (DateTimeParseException e) {
            System.out.println("  [X] Invalid date format. Using today's date.");
            return LocalDate.now();
        }
    }

    // ===========================================================
    //  UI
    // ===========================================================

    private static void printWelcomeBanner() {
        System.out.println();
        System.out.println("  +================================================================+");
        System.out.println("  |                                                                |");
        System.out.println("  |     PERSONAL BUDGET & SUBSCRIPTION ANALYZER                    |");
        System.out.println("  |                                                                |");
        System.out.println("  |     Track your income, expenses & subscriptions.               |");
        System.out.println("  |     Get smart warnings when you're overspending.               |");
        System.out.println("  |                                                                |");
        System.out.println("  +================================================================+");
    }
}
