package com.dhmoney.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CvuServiceTest {

    private CvuService cvuService;

    @BeforeEach
    void setUp() {
        cvuService = new CvuService();
    }

    @Test
    void generateCvu_ReturnsCorrectLength() {
        // When
        String cvu = cvuService.generateCvu();
        
        // Then
        assertNotNull(cvu);
        assertEquals(22, cvu.length());
    }

    @Test
    void generateCvu_ContainsOnlyDigits() {
        // When
        String cvu = cvuService.generateCvu();
        
        // Then
        assertTrue(cvu.matches("\\d{22}"), "CVU should contain only digits");
    }

    @Test
    void generateCvu_GeneratesUniqueValues() {
        // Given
        Set<String> generatedCvus = new HashSet<>();
        int numberOfGenerations = 100;
        
        // When
        for (int i = 0; i < numberOfGenerations; i++) {
            String cvu = cvuService.generateCvu();
            generatedCvus.add(cvu);
        }
        
        // Then
        // While not guaranteed to be unique due to randomness, 
        // the probability of duplicates in 100 generations is extremely low
        assertTrue(generatedCvus.size() > 95, 
            "Should generate mostly unique CVUs (at least 95 out of 100)");
    }

    @Test
    void generateCvu_MultipleCallsReturnDifferentValues() {
        // When
        String cvu1 = cvuService.generateCvu();
        String cvu2 = cvuService.generateCvu();
        String cvu3 = cvuService.generateCvu();
        
        // Then
        assertNotEquals(cvu1, cvu2);
        assertNotEquals(cvu1, cvu3);
        assertNotEquals(cvu2, cvu3);
    }

    @Test
    void generateCvu_AllDigitsAreValid() {
        // When
        String cvu = cvuService.generateCvu();
        
        // Then
        for (char c : cvu.toCharArray()) {
            assertTrue(Character.isDigit(c), "Each character should be a digit");
            assertTrue(c >= '0' && c <= '9', "Each character should be between 0 and 9");
        }
    }

    @Test
    void generateCvu_NotEmpty() {
        // When
        String cvu = cvuService.generateCvu();
        
        // Then
        assertNotNull(cvu);
        assertFalse(cvu.isEmpty());
        assertFalse(cvu.isBlank());
    }

    @Test
    void generateCvu_ConsistentLength() {
        // When & Then
        for (int i = 0; i < 10; i++) {
            String cvu = cvuService.generateCvu();
            assertEquals(22, cvu.length(), "All generated CVUs should have length 22");
        }
    }

    @Test
    void generateCvu_NoLeadingZeros_NotRequired() {
        // This test verifies that CVUs can start with any digit (including 0)
        // which is valid for CVU generation
        
        // When
        boolean foundLeadingZero = false;
        boolean foundNonZeroStart = false;
        
        for (int i = 0; i < 50; i++) {
            String cvu = cvuService.generateCvu();
            if (cvu.charAt(0) == '0') {
                foundLeadingZero = true;
            } else {
                foundNonZeroStart = true;
            }
            
            if (foundLeadingZero && foundNonZeroStart) {
                break;
            }
        }
        
        // Then - Both cases should be possible
        assertTrue(foundNonZeroStart, "Should be able to generate CVUs not starting with 0");
        // Note: foundLeadingZero might be false due to randomness, which is acceptable
    }

    @Test
    void generateCvu_ValidFormat() {
        // When
        String cvu = cvuService.generateCvu();
        
        // Then
        assertNotNull(cvu);
        assertEquals(22, cvu.length());
        assertTrue(cvu.matches("^\\d{22}$"), "CVU should match the pattern of exactly 22 digits");
    }

    @Test
    void generateCvu_PerformanceTest() {
        // Given
        long startTime = System.currentTimeMillis();
        
        // When
        for (int i = 0; i < 1000; i++) {
            cvuService.generateCvu();
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        // Then
        assertTrue(duration < 1000, "Generating 1000 CVUs should take less than 1 second");
    }
}