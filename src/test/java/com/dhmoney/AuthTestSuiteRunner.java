package com.dhmoney;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Authentication Test Suite Runner")
public class AuthTestSuiteRunner {
    
    private final AuthSmokeTestSuite smokeTests = new AuthSmokeTestSuite();
    private final AuthRegressionTestSuite regressionTests = new AuthRegressionTestSuite();
    
    @Test
    @DisplayName("Ejecutar Suite de Smoke Tests")
    public void runSmokeTests() {
        // Los tests individuales se ejecutarán por separado
        System.out.println("Ejecutando Smoke Test Suite...");
    }
    
    @Test
    @DisplayName("Ejecutar Suite de Regression Tests")
    public void runRegressionTests() {
        // Los tests individuales se ejecutarán por separado
        System.out.println("Ejecutando Regression Test Suite...");
    }
}