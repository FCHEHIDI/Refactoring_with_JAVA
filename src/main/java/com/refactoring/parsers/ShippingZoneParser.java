package com.refactoring.parsers;

import com.refactoring.config.BusinessRules;
import com.refactoring.models.ShippingZone;

public class ShippingZoneParser extends CSVParser<ShippingZone> {
    
    public ShippingZoneParser(String filePath) {
        super(filePath);
    }
    
    @Override
    protected ShippingZone parseLine(String line) throws Exception {
        String[] parts = line.split(",");
        
        String zone = parts[0];
        double baseRate = Double.parseDouble(parts[1]);
        double perKgRate = getDoubleValue(parts, 2, BusinessRules.DEFAULT_SHIPPING_PER_KG);
        
        return new ShippingZone(zone, baseRate, perKgRate);
    }
}
