package com.refactoring.calculators;

import com.refactoring.models.CustomerLevel;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;

class DiscountCalculatorTest {
    
    private final DiscountCalculator calculator = new DiscountCalculator();
    
    @Test
    void shouldCalculateVolumeDiscountTier1() {
        var result = calculator.calculate(75.0, CustomerLevel.BASIC, 0.0, null);
        assertThat(result.getVolumeDiscount()).isEqualTo(3.75); // 5%
    }
    
    @Test
    void shouldOverwriteDiscountAtTier2() {
        // Bug preserved: tier 2 overwrites tier 1
        var result = calculator.calculate(150.0, CustomerLevel.BASIC, 0.0, null);
        assertThat(result.getVolumeDiscount()).isEqualTo(15.0); // 10%, not 5%
    }
    
    @Test
    void shouldApplyPremiumDiscountAbove1000() {
        var result = calculator.calculate(1500.0, CustomerLevel.PREMIUM, 0.0, null);
        // 20% of 1500 = 300, but capped at 200
        assertThat(result.getVolumeDiscount()).isEqualTo(200.0);
        assertThat(result.getTotalDiscount()).isEqualTo(200.0);
    }
    
    @Test
    void shouldNotApplyPremiumDiscountForBasic() {
        var result = calculator.calculate(1500.0, CustomerLevel.BASIC, 0.0, null);
        // 15% of 1500 = 225, but capped at 200
        assertThat(result.getVolumeDiscount()).isEqualTo(200.0);
        assertThat(result.getTotalDiscount()).isEqualTo(200.0);
    }
    
    @Test
    void shouldApplyWeekendBonus() {
        LocalDate saturday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        var result = calculator.calculate(100.0, CustomerLevel.BASIC, 0.0, saturday);
        
        // 100 * 5% = 5.0 base discount
        // Weekend bonus = 5.0 * 5% = 0.25
        assertThat(result.getWeekendBonus()).isCloseTo(0.25, within(0.01));
    }
    
    @Test
    void shouldCapTotalDiscountAt200() {
        var result = calculator.calculate(3000.0, CustomerLevel.PREMIUM, 500.0, null);
        assertThat(result.getTotalDiscount()).isEqualTo(200.0);
    }
    
    private org.assertj.core.data.Offset<Double> within(double offset) {
        return org.assertj.core.data.Offset.offset(offset);
    }
}
