package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Represents a user's financial account.
 * Holds monthly income, one-time transactions, and recurring subscriptions.
 * Provides budget analysis and warning reports.
 */
public class Account {

    // -- Threshold constants for budget warnings --
    public static final double SUBSCRIPTION_WARNING_PERCENT = 30.0;   // warn if subs > 30% of income
    public static final double SINGLE_SUB_WARNING_PERCENT = 10.0;     // warn if ONE sub > 10% of income
    public static final double TOTAL_EXPENSE_DANGER_PERCENT = 90.0;   // danger if total > 90%
    public static final double TOTAL_EXPENSE_WARNING_PERCENT = 75.0;  // warning if total > 75%
    public static final double SAVINGS_RECOMMENDED_PERCENT = 20.0;    // recommended minimum savings

    private String ownerName;
    private double monthlyIncome;
    private List<Transaction> transactions;
    private List<Subscription> subscriptions;

    // Constructor
    public Account(String ownerName, double monthlyIncome) {
        if (monthlyIncome <= 0) {
            throw new IllegalArgumentException("Monthly income must be positive.");
        }
        this.ownerName = ownerName;
        this.monthlyIncome = monthlyIncome;
        this.transactions = new ArrayList<>();
        this.subscriptions = new ArrayList<>();
    }

    // -- Transaction Management --

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public boolean removeTransaction(int index) {
        if (index >= 0 && index < transactions.size()) {
            transactions.remove(index);
            return true;
        }
        return false;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // -- Subscription Management --

    public void addSubscription(Subscription s) {
        subscriptions.add(s);
    }

    public boolean removeSubscription(int index) {
        if (index >= 0 && index < subscriptions.size()) {
            subscriptions.remove(index);
            return true;
        }
        return false;
    }

    public boolean cancelSubscription(int index) {
        if (index >= 0 && index < subscriptions.size()) {
            subscriptions.get(index).cancel();
            return true;
        }
        return false;
    }

    public boolean reactivateSubscription(int index) {
        if (index >= 0 && index < subscriptions.size()) {
            subscriptions.get(index).reactivate();
            return true;
        }
        return false;
    }

    public List<Subscription> getSubscriptions() {
        return Collections.unmodifiableList(subscriptions);
    }

    public List<Subscription> getActiveSubscriptions() {
        return subscriptions.stream()
                .filter(Subscription::isActive)
                .collect(Collectors.toList());
    }

    // -- Financial Calculations --

    /**
     * Total of all one-time (non-recurring) transaction amounts.
     */
    public double getTotalOneTimeExpenses() {
        return transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Total monthly cost of all ACTIVE subscriptions (converted to monthly equivalent).
     */
    public double getTotalSubscriptionCostMonthly() {
        return subscriptions.stream()
                .filter(Subscription::isActive)
                .mapToDouble(Subscription::getMonthlyEquivalent)
                .sum();
    }

    /**
     * Total monthly expenses = one-time expenses + subscription monthly cost.
     */
    public double getTotalMonthlyExpenses() {
        return getTotalOneTimeExpenses() + getTotalSubscriptionCostMonthly();
    }

    /**
     * Disposable income = monthly income - total monthly expenses.
     */
    public double getDisposableIncome() {
        return monthlyIncome - getTotalMonthlyExpenses();
    }

    /**
     * Percentage of income spent on all expenses.
     */
    public double getExpensePercentage() {
        return (getTotalMonthlyExpenses() / monthlyIncome) * 100.0;
    }

    /**
     * Percentage of income spent on subscriptions alone.
     */
    public double getSubscriptionPercentage() {
        return (getTotalSubscriptionCostMonthly() / monthlyIncome) * 100.0;
    }

    /**
     * Breakdown of spending by category.
     */
    public Map<Transaction.Category, Double> getSpendingByCategory() {
        Map<Transaction.Category, Double> breakdown = new HashMap<>();

        // Add one-time transactions
        for (Transaction t : transactions) {
            breakdown.merge(t.getCategory(), t.getAmount(), Double::sum);
        }

        // Add active subscriptions (monthly equivalent)
        for (Subscription s : getActiveSubscriptions()) {
            breakdown.merge(s.getCategory(), s.getMonthlyEquivalent(), Double::sum);
        }

        return breakdown;
    }

    // -- Warning & Report Generation --

    /**
     * Generates a list of warning messages based on the current budget state.
     */
    public List<String> generateWarnings() {
        List<String> warnings = new ArrayList<>();

        // 1. Check if total expenses exceed danger/warning thresholds
        double expPct = getExpensePercentage();
        if (expPct > 100.0) {
            warnings.add("[!! CRITICAL !!] You are OVERSPENDING! Expenses exceed income by Rs."
                    + String.format("%,.2f", getTotalMonthlyExpenses() - monthlyIncome)
                    + " (" + String.format("%.1f", expPct) + "% of income).");
        } else if (expPct > TOTAL_EXPENSE_DANGER_PERCENT) {
            warnings.add("[! DANGER !] Total expenses are at " + String.format("%.1f", expPct)
                    + "% of income. You have very little financial cushion!");
        } else if (expPct > TOTAL_EXPENSE_WARNING_PERCENT) {
            warnings.add("[WARNING] Total expenses are at " + String.format("%.1f", expPct)
                    + "% of income. Consider reducing spending.");
        }

        // 2. Check if subscriptions collectively are too high
        double subPct = getSubscriptionPercentage();
        if (subPct > SUBSCRIPTION_WARNING_PERCENT) {
            warnings.add("[WARNING] Subscriptions alone consume " + String.format("%.1f", subPct)
                    + "% of your income (threshold: " + SUBSCRIPTION_WARNING_PERCENT + "%).");
        }

        // 3. Flag individual subscriptions that are disproportionately expensive
        for (Subscription s : getActiveSubscriptions()) {
            double singlePct = (s.getMonthlyEquivalent() / monthlyIncome) * 100.0;
            if (singlePct > SINGLE_SUB_WARNING_PERCENT) {
                warnings.add("[FLAG] \"" + s.getDescription() + "\" costs Rs."
                        + String.format("%,.2f", s.getMonthlyEquivalent())
                        + "/month (" + String.format("%.1f", singlePct)
                        + "% of income). Consider if this is essential.");
            }
        }

        // 4. Check if savings rate is below recommended threshold
        double savingsPercent = 100.0 - expPct;
        if (savingsPercent >= 0 && savingsPercent < SAVINGS_RECOMMENDED_PERCENT) {
            warnings.add("[TIP] You're saving only " + String.format("%.1f", savingsPercent)
                    + "% of your income. Financial experts recommend at least "
                    + SAVINGS_RECOMMENDED_PERCENT + "%.");
        }

        // 5. Check for duplicate or similar subscriptions in the same category
        Map<Transaction.Category, List<Subscription>> subsByCategory = getActiveSubscriptions().stream()
                .collect(Collectors.groupingBy(Subscription::getCategory));
        for (Map.Entry<Transaction.Category, List<Subscription>> entry : subsByCategory.entrySet()) {
            if (entry.getValue().size() > 1) {
                double categoryTotal = entry.getValue().stream()
                        .mapToDouble(Subscription::getMonthlyEquivalent).sum();
                warnings.add("[TIP] You have " + entry.getValue().size()
                        + " subscriptions in \"" + entry.getKey().getDisplayName()
                        + "\" totalling Rs." + String.format("%,.2f", categoryTotal)
                        + "/month. Consider consolidating.");
            }
        }

        if (warnings.isEmpty()) {
            warnings.add("[ALL GOOD] Your budget looks healthy! Keep it up.");
        }

        return warnings;
    }

    // -- Getters & Setters --

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(double monthlyIncome) {
        if (monthlyIncome <= 0) {
            throw new IllegalArgumentException("Monthly income must be positive.");
        }
        this.monthlyIncome = monthlyIncome;
    }
}
