package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents a recurring monthly subscription.
 * Extends Transaction and adds subscription-specific fields like
 * billing cycle, service provider, and active status.
 */
public class Subscription extends Transaction {

    public enum BillingCycle {
        MONTHLY("Monthly", 1),
        QUARTERLY("Quarterly", 3),
        HALF_YEARLY("Half-Yearly", 6),
        YEARLY("Yearly", 12);

        private final String displayName;
        private final int months;

        BillingCycle(String displayName, int months) {
            this.displayName = displayName;
            this.months = months;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getMonths() {
            return months;
        }
    }

    private String serviceProvider;
    private BillingCycle billingCycle;
    private boolean isActive;
    private LocalDate nextBillingDate;

    // Constructor
    public Subscription(String description, double amount, Category category,
                        LocalDate startDate, String serviceProvider, BillingCycle billingCycle) {
        super(description, amount, category, startDate, true);
        this.serviceProvider = serviceProvider;
        this.billingCycle = billingCycle;
        this.isActive = true;
        this.nextBillingDate = startDate.plusMonths(billingCycle.getMonths());
    }

    /**
     * Calculates the effective monthly cost regardless of billing cycle.
     * e.g., a yearly subscription of Rs.1200 costs Rs.100/month.
     */
    public double getMonthlyEquivalent() {
        return getAmount() / billingCycle.getMonths();
    }

    /**
     * Calculates the annual cost of this subscription.
     */
    public double getAnnualCost() {
        return getMonthlyEquivalent() * 12;
    }

    // Cancel subscription
    public void cancel() {
        this.isActive = false;
    }

    // Reactivate subscription
    public void reactivate() {
        this.isActive = true;
        this.nextBillingDate = LocalDate.now().plusMonths(billingCycle.getMonths());
    }

    // Getters & Setters
    public String getServiceProvider() {
        return serviceProvider;
    }

    public void setServiceProvider(String serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = billingCycle;
        this.nextBillingDate = getDate().plusMonths(billingCycle.getMonths());
    }

    public boolean isActive() {
        return isActive;
    }

    public LocalDate getNextBillingDate() {
        return nextBillingDate;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        String status = isActive ? "[Active]" : "[Cancelled]";
        return String.format("%-20s | %-15s | Rs.%,10.2f | %-12s | Rs.%,8.2f/mo | %s | Next: %s",
                getDescription(),
                serviceProvider,
                getAmount(),
                billingCycle.getDisplayName(),
                getMonthlyEquivalent(),
                status,
                isActive ? nextBillingDate.format(fmt) : "N/A");
    }
}
