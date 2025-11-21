package com.refactoring.models;

public class Customer {
    private final String id;
    private final String name;
    private final CustomerLevel level;
    private final String shippingZone;
    private final Currency currency;

    public Customer(String id, String name, CustomerLevel level, String shippingZone, Currency currency) {
        this.id = id;
        this.name = name;
        this.level = level;
        this.shippingZone = shippingZone;
        this.currency = currency;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CustomerLevel getLevel() {
        return level;
    }

    public String getShippingZone() {
        return shippingZone;
    }

    public Currency getCurrency() {
        return currency;
    }
}
