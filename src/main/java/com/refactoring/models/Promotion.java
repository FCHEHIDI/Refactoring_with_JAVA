package com.refactoring.models;

public class Promotion {
    private final String code;
    private final PromotionType type;
    private final double value;
    private final boolean active;

    public Promotion(String code, PromotionType type, double value, boolean active) {
        this.code = code;
        this.type = type;
        this.value = value;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public PromotionType getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public boolean isActive() {
        return active;
    }

    public enum PromotionType {
        PERCENTAGE,
        FIXED
    }
}
