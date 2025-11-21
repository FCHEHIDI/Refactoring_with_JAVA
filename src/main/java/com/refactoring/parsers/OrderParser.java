package com.refactoring.parsers;

import com.refactoring.models.Order;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class OrderParser extends CSVParser<Order> {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");
    
    public OrderParser(String filePath) {
        super(filePath);
    }
    
    @Override
    protected Order parseLine(String line) throws Exception {
        String[] parts = line.split(",");
        
        String id = parts[0];
        String customerId = parts[1];
        String productId = parts[2];
        int quantity = Integer.parseInt(parts[3]);
        double unitPrice = Double.parseDouble(parts[4]);
        
        // Validation like legacy
        if (quantity <= 0 || unitPrice < 0) {
            return null; // Silent skip
        }
        
        LocalDate date = parts.length > 5 && !parts[5].isEmpty() 
            ? LocalDate.parse(parts[5], DATE_FORMATTER) 
            : LocalDate.now();
        
        String promoCode = getStringValue(parts, 6, "");
        
        LocalTime time = parts.length > 7 && !parts[7].isEmpty()
            ? LocalTime.parse(parts[7], TIME_FORMATTER)
            : LocalTime.of(12, 0);
        
        return new Order(id, customerId, productId, quantity, unitPrice, date, time, promoCode);
    }
}
