package com.refactoring.models;

public class Product {
    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private final double weight;
    private final boolean taxable;

    public Product(String id, String name, String category, double price, double weight, boolean taxable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.weight = weight;
        this.taxable = taxable;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public double getWeight() {
        return weight;
    }

    public boolean isTaxable() {
        return taxable;
    }
}
