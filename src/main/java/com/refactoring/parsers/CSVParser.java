package com.refactoring.parsers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for CSV parsing with unified error handling
 */
public abstract class CSVParser<T> {
    
    protected final String filePath;
    
    public CSVParser(String filePath) {
        this.filePath = filePath;
    }
    
    public List<T> parse() throws IOException {
        List<T> results = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            // Skip header
            reader.readLine();
            
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    T item = parseLine(line);
                    if (item != null) {
                        results.add(item);
                    }
                } catch (Exception e) {
                    // Silent skip like legacy - preserve behavior
                    continue;
                }
            }
        }
        
        return results;
    }
    
    protected abstract T parseLine(String line) throws Exception;
    
    protected String getStringValue(String[] parts, int index, String defaultValue) {
        if (parts.length > index && !parts[index].isEmpty()) {
            return parts[index];
        }
        return defaultValue;
    }
    
    protected double getDoubleValue(String[] parts, int index, double defaultValue) {
        if (parts.length > index && !parts[index].isEmpty()) {
            return Double.parseDouble(parts[index]);
        }
        return defaultValue;
    }
    
    protected boolean getBooleanValue(String[] parts, int index, boolean defaultValue) {
        if (parts.length > index && !parts[index].isEmpty()) {
            return parts[index].equalsIgnoreCase("true");
        }
        return defaultValue;
    }
}
