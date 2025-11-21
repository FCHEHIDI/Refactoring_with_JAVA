package com.refactoring.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.refactoring.calculators.*;
import com.refactoring.config.BusinessRules;
import com.refactoring.formatters.ReportFormatter;
import com.refactoring.models.*;
import com.refactoring.parsers.*;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main service that orchestrates the entire order report generation.
 * Coordinates parsers, calculators, and formatter.
 */
public class OrderReportService {
    
    private final String dataPath;
    private final DiscountCalculator discountCalculator;
    private final TaxCalculator taxCalculator;
    private final ShippingCalculator shippingCalculator;
    private final HandlingCalculator handlingCalculator;
    private final LoyaltyPointsCalculator loyaltyPointsCalculator;
    private final ReportFormatter formatter;
    
    public OrderReportService(String dataPath) {
        this.dataPath = dataPath;
        this.discountCalculator = new DiscountCalculator();
        this.taxCalculator = new TaxCalculator();
        this.shippingCalculator = new ShippingCalculator();
        this.handlingCalculator = new HandlingCalculator();
        this.loyaltyPointsCalculator = new LoyaltyPointsCalculator();
        this.formatter = new ReportFormatter();
    }
    
    public String generate() throws IOException {
        // 1. Parse all data
        List<Customer> customers = new CustomerParser(dataPath + "/data/customers.csv").parse();
        List<Product> products = new ProductParser(dataPath + "/data/products.csv").parse();
        List<Order> orders = new OrderParser(dataPath + "/data/orders.csv").parse();
        List<Promotion> promotions = new PromotionParser(dataPath + "/data/promotions.csv").parse();
        List<ShippingZone> shippingZones = new ShippingZoneParser(dataPath + "/data/shipping_zones.csv").parse();
        
        // 2. Calculate loyalty points per customer (BEFORE discounts)
        Map<String, Double> loyaltyPoints = calculateLoyaltyPoints(orders);
        
        // 3. Group orders by customer
        Map<String, List<Order>> ordersByCustomer = orders.stream()
            .collect(Collectors.groupingBy(Order::getCustomerId));
        
        // 4. Process each customer
        List<ReportFormatter.CustomerReport> reports = new ArrayList<>();
        double grandTotal = 0.0;
        double totalTaxCollected = 0.0;
        
        // Sort by customer ID (preserve legacy behavior)
        List<String> sortedCustomerIds = new ArrayList<>(ordersByCustomer.keySet());
        Collections.sort(sortedCustomerIds);
        
        for (String customerId : sortedCustomerIds) {
            Customer customer = findCustomer(customers, customerId);
            if (customer == null) continue;
            
            List<Order> customerOrders = ordersByCustomer.get(customerId);
            
            ReportFormatter.CustomerReport report = processCustomer(
                customer, customerOrders, products, promotions, shippingZones, loyaltyPoints
            );
            
            reports.add(report);
            grandTotal += report.getTotal();
            totalTaxCollected += report.getTaxInCurrency();
        }
        
        // 5. Format output
        String result = formatter.format(reports, grandTotal, totalTaxCollected);
        
        // 6. Side effects like legacy (print + JSON export)
        System.out.println(result);
        exportJson(reports, dataPath + "/output.json");
        
        return result;
    }
    
    private ReportFormatter.CustomerReport processCustomer(
            Customer customer,
            List<Order> orders,
            List<Product> products,
            List<Promotion> promotions,
            List<ShippingZone> shippingZones,
            Map<String, Double> loyaltyPointsMap
    ) {
        double subtotal = 0.0;
        double totalWeight = 0.0;
        double morningBonus = 0.0;
        List<TaxCalculator.OrderItem> taxItems = new ArrayList<>();
        
        // Process each order line
        for (Order order : orders) {
            Product product = findProduct(products, order.getProductId());
            double basePrice = product != null ? product.getPrice() : order.getUnitPrice();
            
            // Apply promotion
            Promotion promo = findPromotion(promotions, order.getPromoCode());
            double discountRate = 0.0;
            double fixedDiscount = 0.0;
            
            if (promo != null && promo.isActive()) {
                if (promo.getType() == Promotion.PromotionType.PERCENTAGE) {
                    discountRate = promo.getValue() / 100.0;
                } else if (promo.getType() == Promotion.PromotionType.FIXED) {
                    fixedDiscount = promo.getValue(); // Bug: applied per line * qty
                }
            }
            
            // Calculate line total with promo
            double lineTotal = order.getQuantity() * basePrice * (1 - discountRate) 
                - fixedDiscount * order.getQuantity();
            
            // Morning bonus (hidden rule)
            if (order.getTime().getHour() < BusinessRules.MORNING_BONUS_HOUR_LIMIT) {
                double bonus = lineTotal * BusinessRules.MORNING_BONUS_RATE;
                morningBonus += bonus;
                lineTotal -= bonus;
            }
            
            subtotal += lineTotal;
            
            // Weight calculation
            double weight = product != null ? product.getWeight() : BusinessRules.DEFAULT_WEIGHT;
            totalWeight += weight * order.getQuantity();
            
            // For tax calculation
            taxItems.add(new TaxCalculator.OrderItem(order.getProductId(), order.getQuantity()));
        }
        
        // Calculate discounts
        double customerLoyaltyPoints = loyaltyPointsMap.getOrDefault(customer.getId(), 0.0);
        DiscountCalculator.DiscountResult discountResult = discountCalculator.calculate(
            subtotal,
            customer.getLevel(),
            customerLoyaltyPoints,
            orders.isEmpty() ? null : orders.get(0).getDate()
        );
        
        double afterDiscount = subtotal - discountResult.getTotalDiscount();
        
        // Calculate tax
        double tax = taxCalculator.calculate(afterDiscount, taxItems, products);
        
        // Calculate shipping
        double shipping = shippingCalculator.calculate(
            subtotal,
            totalWeight,
            customer.getShippingZone(),
            shippingZones
        );
        
        // Calculate handling
        double handling = handlingCalculator.calculate(orders.size());
        
        // Apply currency conversion
        double currencyRate = customer.getCurrency().getConversionRate();
        double total = Math.round((afterDiscount + tax + shipping + handling) * currencyRate * 100.0) / 100.0;
        double taxInCurrency = tax * currencyRate;
        
        return new ReportFormatter.CustomerReport(
            customer,
            subtotal,
            discountResult.getVolumeDiscount(),
            discountResult.getLoyaltyDiscount(),
            discountResult.getTotalDiscount(),
            morningBonus,
            tax,
            taxInCurrency,
            shipping,
            handling,
            total,
            totalWeight,
            orders.size(),
            customerLoyaltyPoints
        );
    }
    
    private Map<String, Double> calculateLoyaltyPoints(List<Order> orders) {
        Map<String, Double> points = new HashMap<>();
        
        for (Order order : orders) {
            points.putIfAbsent(order.getCustomerId(), 0.0);
            double orderTotal = order.getQuantity() * order.getUnitPrice();
            double orderPoints = loyaltyPointsCalculator.calculate(orderTotal);
            points.put(order.getCustomerId(), points.get(order.getCustomerId()) + orderPoints);
        }
        
        return points;
    }
    
    private Customer findCustomer(List<Customer> customers, String id) {
        return customers.stream()
            .filter(c -> c.getId().equals(id))
            .findFirst()
            .orElse(null);
    }
    
    private Product findProduct(List<Product> products, String id) {
        return products.stream()
            .filter(p -> p.getId().equals(id))
            .findFirst()
            .orElse(null);
    }
    
    private Promotion findPromotion(List<Promotion> promotions, String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        return promotions.stream()
            .filter(p -> p.getCode().equals(code))
            .findFirst()
            .orElse(null);
    }
    
    private void exportJson(List<ReportFormatter.CustomerReport> reports, String outputPath) {
        try {
            List<Map<String, Object>> jsonData = new ArrayList<>();
            
            for (ReportFormatter.CustomerReport report : reports) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("customer_id", report.getCustomer().getId());
                entry.put("name", report.getCustomer().getName());
                entry.put("total", report.getTotal());
                entry.put("currency", report.getCustomer().getCurrency().toString());
                entry.put("loyalty_points", (int) Math.floor(report.getLoyaltyPoints()));
                jsonData.add(entry);
            }
            
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            FileWriter writer = new FileWriter(outputPath);
            gson.toJson(jsonData, writer);
            writer.close();
        } catch (IOException e) {
            // Silent like legacy
        }
    }
}
