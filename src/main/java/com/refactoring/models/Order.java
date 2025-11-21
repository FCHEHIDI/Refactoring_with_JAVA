package com.refactoring.models;

import java.time.LocalDate;
import java.time.LocalTime;

public class Order {
    private final String id;
    private final String customerId;
    private final String productId;
    private final int quantity;
    private final double unitPrice;
    private final LocalDate date;
    private final LocalTime time;
    private final String promoCode;

    public Order(String id, String customerId, String productId, int quantity, double unitPrice, 
                 LocalDate date, LocalTime time, String promoCode) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.date = date;
        this.time = time;
        this.promoCode = promoCode;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getPromoCode() {
        return promoCode;
    }
}
