package com.refactoring.calculators;

import com.refactoring.config.BusinessRules;

/**
 * Calculates loyalty points from order total
 */
public class LoyaltyPointsCalculator {
    
    public double calculate(double orderTotal) {
        return orderTotal * BusinessRules.LOYALTY_POINTS_RATE;
    }
}
