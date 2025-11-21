package com.refactoring.calculators;

import com.refactoring.config.BusinessRules;
import com.refactoring.models.ShippingZone;

import java.util.List;

/**
 * Calculates shipping costs with complex tiered logic:
 * - Free shipping if subtotal >= threshold
 * - Weight-based tiers with different rates
 * - Heavy weight surcharge even for free shipping
 * - Remote zone multiplier
 */
public class ShippingCalculator {
    
    public double calculate(
            double subtotal,
            double totalWeight,
            String zoneName,
            List<ShippingZone> zones
    ) {
        ShippingZone zone = findZone(zones, zoneName);
        double baseRate = zone != null ? zone.getBaseRate() : BusinessRules.DEFAULT_SHIPPING_BASE;
        double perKgRate = zone != null ? zone.getPerKgRate() : BusinessRules.DEFAULT_SHIPPING_PER_KG;
        
        double shipping = 0.0;
        
        if (subtotal < BusinessRules.FREE_SHIPPING_THRESHOLD) {
            shipping = calculateTieredShipping(totalWeight, baseRate, perKgRate);
            shipping = applyRemoteZoneMultiplier(shipping, zoneName);
        } else {
            // Free shipping but heavy weight surcharge
            if (totalWeight > BusinessRules.SHIPPING_HEAVY_THRESHOLD) {
                shipping = (totalWeight - BusinessRules.SHIPPING_HEAVY_THRESHOLD) 
                    * BusinessRules.SHIPPING_HEAVY_RATE;
            }
        }
        
        return shipping;
    }
    
    private double calculateTieredShipping(double weight, double baseRate, double perKgRate) {
        if (weight > BusinessRules.SHIPPING_WEIGHT_TIER_2) {
            // Above tier 2: base + extra weight * perKgRate
            return baseRate + (weight - BusinessRules.SHIPPING_WEIGHT_TIER_2) * perKgRate;
        } else if (weight > BusinessRules.SHIPPING_WEIGHT_TIER_1) {
            // Between tier 1 and tier 2: special rate (hidden rule)
            return baseRate + (weight - BusinessRules.SHIPPING_WEIGHT_TIER_1) 
                * BusinessRules.SHIPPING_WEIGHT_TIER_1_RATE;
        } else {
            // Below tier 1: just base rate
            return baseRate;
        }
    }
    
    private double applyRemoteZoneMultiplier(double shipping, String zoneName) {
        if ("ZONE3".equals(zoneName) || "ZONE4".equals(zoneName)) {
            return shipping * BusinessRules.SHIPPING_REMOTE_ZONE_MULTIPLIER;
        }
        return shipping;
    }
    
    private ShippingZone findZone(List<ShippingZone> zones, String zoneName) {
        return zones.stream()
                .filter(z -> z.getZone().equals(zoneName))
                .findFirst()
                .orElse(null);
    }
}
