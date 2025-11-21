package com.refactoring;

import com.refactoring.services.OrderReportService;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Golden Master Test - ensures refactored code produces identical output to legacy
 */
class GoldenMasterTest {
    
    @Test
    void shouldProduceIdenticalOutputToLegacy() throws IOException {
        // Arrange
        String basePath = System.getProperty("user.dir") + "/legacy";
        String expectedOutputPath = System.getProperty("user.dir") + "/results.txt";
        
        // Read expected output from legacy run
        String expectedOutput = Files.readString(Paths.get(expectedOutputPath));
        
        // Act
        OrderReportService service = new OrderReportService(basePath);
        String actualOutput = service.generate();
        
        // Assert - character by character comparison
        assertThat(actualOutput)
            .as("Refactored output must match legacy output exactly")
            .isEqualTo(expectedOutput);
    }
}
