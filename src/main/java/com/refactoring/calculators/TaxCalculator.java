package com.refactoring.calculators;

import com.refactoring.config.BusinessRules;
import com.refactoring.models.Product;

import java.util.List;

/**
 * Calculates tax with two strategies:
 * - If all products are taxable: apply tax on discounted subtotal
 * - If some products are non-taxable: calculate tax per item
 */
public class TaxCalculator {
    
    public double calculate(double afterDiscount, List<OrderItem> items, List<Product> allProducts) {
        boolean allTaxable = areAllProductsTaxable(items, allProducts);
        
        if (allTaxable) {
            return calculateGlobalTax(afterDiscount);
        } else {
            return calculatePerItemTax(items, allProducts);
        }
    }
    
    private boolean areAllProductsTaxable(List<OrderItem> items, List<Product> allProducts) {
        for (OrderItem item : items) {
            Product product = findProduct(allProducts, item.getProductId());
            if (product != null && !product.isTaxable()) {
                return false;
            }
        }
        return true;
    }
    
    private double calculateGlobalTax(double afterDiscount) {
        double tax = afterDiscount * BusinessRules.TAX_RATE;
        return Math.round(tax * 100.0) / 100.0; // Round to 2 decimals like legacy
    }
    
    private double calculatePerItemTax(List<OrderItem> items, List<Product> allProducts) {
        double tax = 0.0;
        
        for (OrderItem item : items) {
            Product product = findProduct(allProducts, item.getProductId());
            if (product != null && product.isTaxable()) {
                double itemPrice = product.getPrice();
                tax += item.getQuantity() * itemPrice * BusinessRules.TAX_RATE;
            }
        }
        
        return Math.round(tax * 100.0) / 100.0; // Round to 2 decimals
    }
    
    private Product findProduct(List<Product> products, String productId) {
        return products.stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst()
                .orElse(null);
    }
    
    public static class OrderItem {
        private final String productId;
        private final int quantity;
        
        public OrderItem(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
        
        public String getProductId() {
            return productId;
        }
        
        public int getQuantity() {
            return quantity;
        }
    }
}
