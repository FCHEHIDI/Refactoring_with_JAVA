package com.refactoring;

import com.refactoring.services.OrderReportService;

import java.io.IOException;

/**
 * Main entry point for the refactored order report application
 */
public class Main {
    
    public static void main(String[] args) {
        try {
            String basePath = System.getProperty("user.dir") + "/legacy";
            OrderReportService service = new OrderReportService(basePath);
            service.generate();
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
