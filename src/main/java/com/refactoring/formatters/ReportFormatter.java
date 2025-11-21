package com.refactoring.formatters;

import com.refactoring.models.Customer;

import java.util.List;

/**
 * Formats the order report output to match legacy format exactly
 */
public class ReportFormatter {
    
    public String format(List<CustomerReport> reports, double grandTotal, double totalTax) {
        StringBuilder output = new StringBuilder();
        
        for (CustomerReport report : reports) {
            appendCustomerSection(output, report);
        }
        
        appendSummary(output, grandTotal, totalTax);
        
        return output.toString();
    }
    
    private void appendCustomerSection(StringBuilder sb, CustomerReport report) {
        Customer customer = report.getCustomer();
        
        sb.append(String.format("Customer: %s (%s)%n", customer.getName(), customer.getId()));
        sb.append(String.format("Level: %s | Zone: %s | Currency: %s%n", 
            customer.getLevel(), customer.getShippingZone(), customer.getCurrency()));
        
        sb.append(String.format("Subtotal: %.2f%n", report.getSubtotal()));
        sb.append(String.format("Discount: %.2f%n", report.getTotalDiscount()));
        sb.append(String.format("  - Volume discount: %.2f%n", report.getVolumeDiscount()));
        sb.append(String.format("  - Loyalty discount: %.2f%n", report.getLoyaltyDiscount()));
        
        if (report.getMorningBonus() > 0) {
            sb.append(String.format("  - Morning bonus: %.2f%n", report.getMorningBonus()));
        }
        
        sb.append(String.format("Tax: %.2f%n", report.getTaxInCurrency()));
        sb.append(String.format("Shipping (%s, %.1fkg): %.2f%n", 
            customer.getShippingZone(), report.getTotalWeight(), report.getShipping()));
        
        if (report.getHandling() > 0) {
            sb.append(String.format("Handling (%d items): %.2f%n", 
                report.getItemCount(), report.getHandling()));
        }
        
        sb.append(String.format("Total: %.2f %s%n", report.getTotal(), customer.getCurrency()));
        sb.append(String.format("Loyalty Points: %d%n", (int) Math.floor(report.getLoyaltyPoints())));
        sb.append(String.format("%n"));
    }
    
    private void appendSummary(StringBuilder sb, double grandTotal, double totalTax) {
        sb.append(String.format("Grand Total: %.2f EUR%n", grandTotal));
        sb.append(String.format("Total Tax Collected: %.2f EUR%n", totalTax));
    }
    
    public static class CustomerReport {
        private final Customer customer;
        private final double subtotal;
        private final double volumeDiscount;
        private final double loyaltyDiscount;
        private final double totalDiscount;
        private final double morningBonus;
        private final double tax;
        private final double taxInCurrency;
        private final double shipping;
        private final double handling;
        private final double total;
        private final double totalWeight;
        private final int itemCount;
        private final double loyaltyPoints;
        
        public CustomerReport(Customer customer, double subtotal, double volumeDiscount, 
                            double loyaltyDiscount, double totalDiscount, double morningBonus,
                            double tax, double taxInCurrency, double shipping, double handling, 
                            double total, double totalWeight, int itemCount, double loyaltyPoints) {
            this.customer = customer;
            this.subtotal = subtotal;
            this.volumeDiscount = volumeDiscount;
            this.loyaltyDiscount = loyaltyDiscount;
            this.totalDiscount = totalDiscount;
            this.morningBonus = morningBonus;
            this.tax = tax;
            this.taxInCurrency = taxInCurrency;
            this.shipping = shipping;
            this.handling = handling;
            this.total = total;
            this.totalWeight = totalWeight;
            this.itemCount = itemCount;
            this.loyaltyPoints = loyaltyPoints;
        }
        
        public Customer getCustomer() { return customer; }
        public double getSubtotal() { return subtotal; }
        public double getVolumeDiscount() { return volumeDiscount; }
        public double getLoyaltyDiscount() { return loyaltyDiscount; }
        public double getTotalDiscount() { return totalDiscount; }
        public double getMorningBonus() { return morningBonus; }
        public double getTax() { return tax; }
        public double getTaxInCurrency() { return taxInCurrency; }
        public double getShipping() { return shipping; }
        public double getHandling() { return handling; }
        public double getTotal() { return total; }
        public double getTotalWeight() { return totalWeight; }
        public int getItemCount() { return itemCount; }
        public double getLoyaltyPoints() { return loyaltyPoints; }
    }
}
