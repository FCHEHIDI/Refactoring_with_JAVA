package com.refactoring.calculators;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShippingCalculatorTest {
    
    private final ShippingCalculator calculator = new ShippingCalculator();
    
    @Test
    void shouldBeFreeWhenSubtotalAboveThreshold() {
        double shipping = calculator.calculate(60.0, 5.0, "ZONE1", java.util.List.of());
        assertThat(shipping).isEqualTo(0.0);
    }
    
    @Test
    void shouldChargeHeavySurchargeEvenWithFreeShipping() {
        // Above threshold but heavy weight
        double shipping = calculator.calculate(100.0, 25.0, "ZONE1", java.util.List.of());
        assertThat(shipping).isEqualTo(1.25); // (25 - 20) * 0.25
    }
    
    @Test
    void shouldApplyRemoteZoneMultiplier() {
        var zone = new com.refactoring.models.ShippingZone("ZONE3", 5.0, 0.5);
        double shipping = calculator.calculate(30.0, 3.0, "ZONE3", java.util.List.of(zone));
        
        double baseShipping = 5.0;
        double expected = baseShipping * 1.2; // Remote zone multiplier
        assertThat(shipping).isEqualTo(expected);
    }
}
