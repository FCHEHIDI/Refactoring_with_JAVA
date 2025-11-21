package com.refactoring.parsers;

import com.refactoring.models.Customer;
import com.refactoring.models.CustomerLevel;
import com.refactoring.models.Currency;

public class CustomerParser extends CSVParser<Customer> {
    
    public CustomerParser(String filePath) {
        super(filePath);
    }
    
    @Override
    protected Customer parseLine(String line) throws Exception {
        String[] parts = line.split(",");
        
        String id = parts[0];
        String name = parts[1];
        
        CustomerLevel level = CustomerLevel.valueOf(
            getStringValue(parts, 2, "BASIC")
        );
        
        String shippingZone = getStringValue(parts, 3, "ZONE1");
        
        Currency currency = Currency.valueOf(
            getStringValue(parts, 4, "EUR")
        );
        
        return new Customer(id, name, level, shippingZone, currency);
    }
}
