package com.refactoring.config;

/**
 * Centralizes all business rules constants extracted from legacy code.
 * All magic numbers are now named and documented.
 */
public class BusinessRules {
    
    // Tax Configuration
    public static final double TAX_RATE = 0.20;
    
    // Volume Discount Tiers (IMPORTANT: Thresholds overwrite each other in legacy - preserve this bug!)
    public static final double DISCOUNT_TIER_1_THRESHOLD = 50.0;
    public static final double DISCOUNT_TIER_1_RATE = 0.05;
    
    public static final double DISCOUNT_TIER_2_THRESHOLD = 100.0;
    public static final double DISCOUNT_TIER_2_RATE = 0.10;
    
    public static final double DISCOUNT_TIER_3_THRESHOLD = 500.0;
    public static final double DISCOUNT_TIER_3_RATE = 0.15;
    
    public static final double DISCOUNT_PREMIUM_THRESHOLD = 1000.0;
    public static final double DISCOUNT_PREMIUM_RATE = 0.20;
    
    // Loyalty Points
    public static final double LOYALTY_POINTS_RATE = 0.01;
    
    public static final double LOYALTY_DISCOUNT_TIER_1_THRESHOLD = 100.0;
    public static final double LOYALTY_DISCOUNT_TIER_1_RATE = 0.10;
    public static final double LOYALTY_DISCOUNT_TIER_1_CAP = 50.0;
    
    public static final double LOYALTY_DISCOUNT_TIER_2_THRESHOLD = 500.0;
    public static final double LOYALTY_DISCOUNT_TIER_2_RATE = 0.15;
    public static final double LOYALTY_DISCOUNT_TIER_2_CAP = 100.0;
    
    // Maximum Discount Cap
    public static final double MAX_DISCOUNT = 200.0;
    
    // Temporal Bonuses (Hidden Rules)
    public static final int MORNING_BONUS_HOUR_LIMIT = 10;
    public static final double MORNING_BONUS_RATE = 0.03;
    
    public static final double WEEKEND_BONUS_MULTIPLIER = 1.05;
    public static final int SUNDAY = 1;  // Calendar.SUNDAY
    public static final int SATURDAY = 7; // Calendar.SATURDAY
    
    // Shipping Configuration
    public static final double FREE_SHIPPING_THRESHOLD = 50.0;
    
    public static final double SHIPPING_WEIGHT_TIER_1 = 5.0;
    public static final double SHIPPING_WEIGHT_TIER_1_RATE = 0.3;
    
    public static final double SHIPPING_WEIGHT_TIER_2 = 10.0;
    
    public static final double SHIPPING_HEAVY_THRESHOLD = 20.0;
    public static final double SHIPPING_HEAVY_RATE = 0.25;
    
    public static final double SHIPPING_REMOTE_ZONE_MULTIPLIER = 1.2;
    
    // Handling Fees
    public static final int HANDLING_FEE_ITEM_THRESHOLD_1 = 10;
    public static final int HANDLING_FEE_ITEM_THRESHOLD_2 = 20;
    public static final double HANDLING_FEE_BASE = 2.5;
    
    // Default Values
    public static final double DEFAULT_SHIPPING_BASE = 5.0;
    public static final double DEFAULT_SHIPPING_PER_KG = 0.5;
    public static final double DEFAULT_WEIGHT = 1.0;
    
    private BusinessRules() {
        // Utility class, no instantiation
    }
}
