package com.refactoring.models;

public class ShippingZone {
    private final String zone;
    private final double baseRate;
    private final double perKgRate;

    public ShippingZone(String zone, double baseRate, double perKgRate) {
        this.zone = zone;
        this.baseRate = baseRate;
        this.perKgRate = perKgRate;
    }

    public String getZone() {
        return zone;
    }

    public double getBaseRate() {
        return baseRate;
    }

    public double getPerKgRate() {
        return perKgRate;
    }
}
