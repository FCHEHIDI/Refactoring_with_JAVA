package com.refactoring.calculators;

import com.refactoring.config.BusinessRules;
import com.refactoring.models.CustomerLevel;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Calculates all discount types while preserving legacy bugs:
 * - Volume discounts overwrite instead of accumulating
 * - Weekend bonus multiplies the discount
 */
public class DiscountCalculator {
    
    public DiscountResult calculate(
            double subtotal,
            CustomerLevel level,
            double loyaltyPoints,
            LocalDate orderDate
    ) {
        double volumeDiscount = calculateVolumeDiscount(subtotal, level);
        double loyaltyDiscount = calculateLoyaltyDiscount(loyaltyPoints);
        double weekendBonus = calculateWeekendBonus(volumeDiscount, orderDate);
        
        // Apply weekend bonus to volume discount
        volumeDiscount = volumeDiscount + weekendBonus;
        
        // Cap total discount
        double totalDiscount = volumeDiscount + loyaltyDiscount;
        if (totalDiscount > BusinessRules.MAX_DISCOUNT) {
            double ratio = totalDiscount > 0 ? BusinessRules.MAX_DISCOUNT / totalDiscount : 1.0;
            volumeDiscount = volumeDiscount * ratio;
            loyaltyDiscount = loyaltyDiscount * ratio;
            totalDiscount = BusinessRules.MAX_DISCOUNT;
        }
        
        return new DiscountResult(volumeDiscount, loyaltyDiscount, weekendBonus, totalDiscount);
    }
    
    /**
     * IMPORTANT: Preserves legacy bug - each tier overwrites previous one
     */
    private double calculateVolumeDiscount(double subtotal, CustomerLevel level) {
        double discount = 0.0;
        
        if (subtotal > BusinessRules.DISCOUNT_TIER_1_THRESHOLD) {
            discount = subtotal * BusinessRules.DISCOUNT_TIER_1_RATE;
        }
        if (subtotal > BusinessRules.DISCOUNT_TIER_2_THRESHOLD) {
            discount = subtotal * BusinessRules.DISCOUNT_TIER_2_RATE; // Overwrites!
        }
        if (subtotal > BusinessRules.DISCOUNT_TIER_3_THRESHOLD) {
            discount = subtotal * BusinessRules.DISCOUNT_TIER_3_RATE; // Overwrites!
        }
        if (subtotal > BusinessRules.DISCOUNT_PREMIUM_THRESHOLD && level == CustomerLevel.PREMIUM) {
            discount = subtotal * BusinessRules.DISCOUNT_PREMIUM_RATE; // Overwrites!
        }
        
        return discount;
    }
    
    /**
     * IMPORTANT: Preserves legacy bug - higher tier overwrites lower tier
     */
    private double calculateLoyaltyDiscount(double loyaltyPoints) {
        double discount = 0.0;
        
        if (loyaltyPoints > BusinessRules.LOYALTY_DISCOUNT_TIER_1_THRESHOLD) {
            discount = Math.min(
                loyaltyPoints * BusinessRules.LOYALTY_DISCOUNT_TIER_1_RATE,
                BusinessRules.LOYALTY_DISCOUNT_TIER_1_CAP
            );
        }
        if (loyaltyPoints > BusinessRules.LOYALTY_DISCOUNT_TIER_2_THRESHOLD) {
            discount = Math.min(
                loyaltyPoints * BusinessRules.LOYALTY_DISCOUNT_TIER_2_RATE,
                BusinessRules.LOYALTY_DISCOUNT_TIER_2_CAP
            ); // Overwrites!
        }
        
        return discount;
    }
    
    /**
     * Hidden rule: 5% bonus on discount if order is on weekend
     */
    private double calculateWeekendBonus(double volumeDiscount, LocalDate date) {
        if (date == null) {
            return 0.0;
        }
        
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SUNDAY || dayOfWeek == DayOfWeek.SATURDAY) {
            return volumeDiscount * (BusinessRules.WEEKEND_BONUS_MULTIPLIER - 1.0);
        }
        
        return 0.0;
    }
    
    public static class DiscountResult {
        private final double volumeDiscount;
        private final double loyaltyDiscount;
        private final double weekendBonus;
        private final double totalDiscount;
        
        public DiscountResult(double volumeDiscount, double loyaltyDiscount, double weekendBonus, double totalDiscount) {
            this.volumeDiscount = volumeDiscount;
            this.loyaltyDiscount = loyaltyDiscount;
            this.weekendBonus = weekendBonus;
            this.totalDiscount = totalDiscount;
        }
        
        public double getVolumeDiscount() {
            return volumeDiscount;
        }
        
        public double getLoyaltyDiscount() {
            return loyaltyDiscount;
        }
        
        public double getWeekendBonus() {
            return weekendBonus;
        }
        
        public double getTotalDiscount() {
            return totalDiscount;
        }
    }
}
