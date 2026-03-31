package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single financial transaction (expense or income adjustment).
 * Each transaction has an amount, category, description, and date.
 */
public class Transaction {

    public enum Category {
        FOOD("Food & Dining"),
        TRANSPORT("Transportation"),
        UTILITIES("Utilities"),
        ENTERTAINMENT("Entertainment"),
        SHOPPING("Shopping"),
        HEALTH("Health & Fitness"),
        EDUCATION("Education"),
        PERSONAL("Personal Care"),
        MISC("Miscellaneous");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private String description;
    private double amount;
    private Category category;
    private LocalDate date;
    private boolean isRecurring;

    // Constructor
    public Transaction(String description, double amount, Category category, LocalDate date) {
        if (amount < 0) {
            throw new IllegalArgumentException("Transaction amount cannot be negative.");
        }
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.isRecurring = false;
    }

    // Overloaded constructor with recurring flag
    public Transaction(String description, double amount, Category category, LocalDate date, boolean isRecurring) {
        this(description, amount, category, date);
        this.isRecurring = isRecurring;
    }

    // Getters & Setters
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Transaction amount cannot be negative.");
        }
        this.amount = amount;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public boolean isRecurring() {
        return isRecurring;
    }

    public void setRecurring(boolean recurring) {
        isRecurring = recurring;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        return String.format("%-25s | Rs.%,10.2f | %-18s | %s%s",
                description,
                amount,
                category.getDisplayName(),
                date.format(fmt),
                isRecurring ? " [Recurring]" : "");
    }
}
