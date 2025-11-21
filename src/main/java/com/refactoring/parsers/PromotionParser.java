package com.refactoring.parsers;

import com.refactoring.models.Promotion;

public class PromotionParser extends CSVParser<Promotion> {
    
    public PromotionParser(String filePath) {
        super(filePath);
    }
    
    @Override
    protected Promotion parseLine(String line) throws Exception {
        String[] parts = line.split(",");
        
        String code = parts[0];
        Promotion.PromotionType type = Promotion.PromotionType.valueOf(parts[1]);
        double value = Double.parseDouble(parts[2]);
        boolean active = !getStringValue(parts, 3, "true").equals("false");
        
        return new Promotion(code, type, value, active);
    }
}
