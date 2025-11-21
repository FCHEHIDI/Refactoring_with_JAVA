package com.refactoring.calculators;

import com.refactoring.config.BusinessRules;

/**
 * Calculates handling fees based on item count
 */
public class HandlingCalculator {
    
    public double calculate(int itemCount) {
        double handling = 0.0;
        
        if (itemCount > BusinessRules.HANDLING_FEE_ITEM_THRESHOLD_1) {
            handling = BusinessRules.HANDLING_FEE_BASE;
        }
        if (itemCount > BusinessRules.HANDLING_FEE_ITEM_THRESHOLD_2) {
            handling = BusinessRules.HANDLING_FEE_BASE * 2; // Overwrites - double fee
        }
        
        return handling;
    }
}
