package util;

import model.Account;
import model.Subscription;
import model.Transaction;

import java.util.List;
import java.util.Map;

/**
 * Utility class to generate formatted text-based reports for the console.
 * Produces budget summaries, subscription reports, and warning dashboards.
 */
public class ReportGenerator {

    private static final String LINE = repeat('=', 80);
    private static final String THIN_LINE = repeat('-', 80);

    private ReportGenerator() {
        // Utility class -- prevent instantiation
    }

    /**
     * Prints the full budget dashboard including summary, subscriptions,
     * category breakdown, and warnings.
     */
    public static void printFullReport(Account account) {
        printHeader("BUDGET DASHBOARD -- " + account.getOwnerName());
        printIncomeSummary(account);
        System.out.println();
        printSubscriptionReport(account);
        System.out.println();
        printCategoryBreakdown(account);
        System.out.println();
        printWarningReport(account);
        printFooter();
    }

    /**
     * Prints income vs. expense summary with a visual progress bar.
     */
    public static void printIncomeSummary(Account account) {
        printSubHeader("INCOME & EXPENSE SUMMARY");

        double income = account.getMonthlyIncome();
        double oneTime = account.getTotalOneTimeExpenses();
        double subs = account.getTotalSubscriptionCostMonthly();
        double total = account.getTotalMonthlyExpenses();
        double disposable = account.getDisposableIncome();
        double expPct = account.getExpensePercentage();

        System.out.printf("  Monthly Income          : Rs.%,12.2f%n", income);
        System.out.printf("  One-Time Expenses       : Rs.%,12.2f%n", oneTime);
        System.out.printf("  Subscription Costs (mo) : Rs.%,12.2f%n", subs);
        System.out.println("  " + THIN_LINE.substring(0, 45));
        System.out.printf("  Total Monthly Expenses  : Rs.%,12.2f  (%.1f%% of income)%n", total, expPct);
        System.out.printf("  Disposable Income       : Rs.%,12.2f%n", disposable);

        // Visual budget bar
        System.out.println();
        System.out.println("  Budget Usage:");
        printProgressBar(expPct);
    }

    /**
     * Prints a table of all subscriptions (active and cancelled).
     */
    public static void printSubscriptionReport(Account account) {
        printSubHeader("SUBSCRIPTIONS");

        List<Subscription> subs = account.getSubscriptions();
        if (subs.isEmpty()) {
            System.out.println("  No subscriptions added yet.");
            return;
        }

        System.out.printf("  %-4s %-20s %-15s %14s  %-12s %12s  %-12s  %s%n",
                "#", "Name", "Provider", "Amount", "Cycle", "Monthly", "Status", "Next Billing");
        System.out.println("  " + THIN_LINE.substring(0, 78));

        int idx = 1;
        for (Subscription s : subs) {
            String status = s.isActive() ? "[Active]" : "[Cancelled]";
            String nextBill = s.isActive() ? s.getNextBillingDate().toString() : "N/A";
            System.out.printf("  %-4d %-20s %-15s Rs.%,10.2f  %-12s Rs.%,8.2f  %-12s  %s%n",
                    idx++,
                    truncate(s.getDescription(), 20),
                    truncate(s.getServiceProvider(), 15),
                    s.getAmount(),
                    s.getBillingCycle().getDisplayName(),
                    s.getMonthlyEquivalent(),
                    status,
                    nextBill);
        }

        System.out.println();
        System.out.printf("  Total Active Subscription Cost: Rs.%,.2f/month  |  Rs.%,.2f/year%n",
                account.getTotalSubscriptionCostMonthly(),
                account.getTotalSubscriptionCostMonthly() * 12);
    }

    /**
     * Prints spending breakdown by category with percentage bars.
     */
    public static void printCategoryBreakdown(Account account) {
        printSubHeader("SPENDING BY CATEGORY");

        Map<Transaction.Category, Double> breakdown = account.getSpendingByCategory();
        if (breakdown.isEmpty()) {
            System.out.println("  No expenses recorded yet.");
            return;
        }

        double total = account.getTotalMonthlyExpenses();

        System.out.printf("  %-20s %14s %8s  %s%n", "Category", "Amount", "Share", "");
        System.out.println("  " + THIN_LINE.substring(0, 60));

        // Sort by amount descending
        breakdown.entrySet().stream()
                .sorted(Map.Entry.<Transaction.Category, Double>comparingByValue().reversed())
                .forEach(entry -> {
                    double pct = (entry.getValue() / total) * 100.0;
                    int barLen = (int) (pct / 2.5); // scale to ~40 chars max
                    String bar = repeat('#', Math.max(1, barLen));
                    System.out.printf("  %-20s Rs.%,10.2f  %5.1f%%  %s%n",
                            entry.getKey().getDisplayName(),
                            entry.getValue(),
                            pct,
                            bar);
                });
    }

    /**
     * Prints all warnings/tips generated by the Account analysis.
     */
    public static void printWarningReport(Account account) {
        printSubHeader("BUDGET WARNINGS & TIPS");

        List<String> warnings = account.generateWarnings();
        for (String w : warnings) {
            System.out.println("  " + w);
        }
    }

    /**
     * Prints a list of one-time transactions.
     */
    public static void printTransactionList(Account account) {
        printSubHeader("ONE-TIME TRANSACTIONS");

        List<Transaction> txns = account.getTransactions();
        if (txns.isEmpty()) {
            System.out.println("  No transactions recorded yet.");
            return;
        }

        System.out.printf("  %-4s %-25s %14s  %-18s  %s%n",
                "#", "Description", "Amount", "Category", "Date");
        System.out.println("  " + THIN_LINE.substring(0, 78));

        int idx = 1;
        for (Transaction t : txns) {
            System.out.printf("  %-4d %-25s Rs.%,10.2f  %-18s  %s%n",
                    idx++,
                    truncate(t.getDescription(), 25),
                    t.getAmount(),
                    t.getCategory().getDisplayName(),
                    t.getDate());
        }

        System.out.printf("%n  Total One-Time Expenses: Rs.%,.2f%n", account.getTotalOneTimeExpenses());
    }

    // -- Helper Methods --

    private static void printHeader(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println(centerText(title, 80));
        System.out.println(LINE);
    }

    private static void printSubHeader(String title) {
        System.out.println("  +-- " + title + " " + repeat('-', Math.max(0, 70 - title.length())) + "+");
    }

    private static void printFooter() {
        System.out.println();
        System.out.println(LINE);
        System.out.println(centerText("End of Report", 80));
        System.out.println(LINE);
        System.out.println();
    }

    private static void printProgressBar(double percentage) {
        int totalWidth = 50;
        int filled = (int) Math.min(totalWidth, (percentage / 100.0) * totalWidth);
        int empty = totalWidth - filled;

        String label;
        if (percentage > 100) label = "OVER BUDGET!";
        else if (percentage > 90) label = "CRITICAL";
        else if (percentage > 75) label = "HIGH";
        else if (percentage > 50) label = "MODERATE";
        else label = "HEALTHY";

        System.out.printf("  [%s%s] %.1f%% -- %s%n",
                repeat('#', filled),
                repeat('.', empty),
                percentage,
                label);
    }

    private static String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return repeat(' ', Math.max(0, padding)) + text;
    }

    private static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 2) + "..";
    }

    /**
     * Repeats a character n times. Replaces String.repeat() for clarity
     * and uses only ASCII-safe characters.
     */
    private static String repeat(char c, int count) {
        if (count <= 0) return "";
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
