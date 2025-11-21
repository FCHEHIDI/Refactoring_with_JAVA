package com.refactoring.models;

public enum Currency {
    EUR(1.0),
    USD(1.1),
    GBP(0.85);

    private final double conversionRate;

    Currency(double conversionRate) {
        this.conversionRate = conversionRate;
    }

    public double getConversionRate() {
        return conversionRate;
    }
}
