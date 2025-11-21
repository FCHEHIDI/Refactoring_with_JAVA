package com.refactoring.parsers;

import com.refactoring.config.BusinessRules;
import com.refactoring.models.Product;

public class ProductParser extends CSVParser<Product> {
    
    public ProductParser(String filePath) {
        super(filePath);
    }
    
    @Override
    protected Product parseLine(String line) throws Exception {
        String[] parts = line.split(",");
        
        String id = parts[0];
        String name = parts[1];
        String category = parts[2];
        double price = Double.parseDouble(parts[3]);
        double weight = getDoubleValue(parts, 4, BusinessRules.DEFAULT_WEIGHT);
        boolean taxable = getBooleanValue(parts, 5, true);
        
        return new Product(id, name, category, price, weight, taxable);
    }
}
