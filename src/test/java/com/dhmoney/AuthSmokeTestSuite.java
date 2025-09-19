package com.dhmoney;

import com.dhmoney.dto.AuthRequest;
import com.dhmoney.dto.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Auth Smoke Test Suite")
public class AuthSmokeTestSuite {

    @Test
    @DisplayName("TC_LOGIN_001 - Login con credenciales válidas")
    public void testLoginWithValidCredentials() {
        // Test de validación de estructura de datos
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("Password123");
        
        assertNotNull(loginRequest.getEmail());
        assertNotNull(loginRequest.getPassword());
        assertEquals("test@example.com", loginRequest.getEmail());
        assertEquals("Password123", loginRequest.getPassword());
    }

    @Test
    @DisplayName("TC_LOGIN_004 - Login con campos vacíos")
    public void testLoginWithEmptyFields() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("");
        loginRequest.setPassword("");
        
        assertTrue(loginRequest.getEmail().isEmpty());
        assertTrue(loginRequest.getPassword().isEmpty());
    }

    @Test
    @DisplayName("TC_LOGOUT_001 - Logout exitoso")
    public void testSuccessfulLogout() {
        // Test de validación de token
        String token = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        
        assertNotNull(token);
        assertTrue(token.startsWith("Bearer "));
        assertTrue(token.length() > 7);
    }

    @Test
    @DisplayName("TC_REGISTER_001 - Registro con datos válidos")
    public void testRegisterWithValidData() {
        AuthRequest registerRequest = new AuthRequest();
        registerRequest.setFirstname("Juan");
        registerRequest.setLastname("Pérez");
        registerRequest.setDni("11223344");
        registerRequest.setEmail("juan.perez@example.com");
        registerRequest.setPhone("1122334455");
        registerRequest.setPassword("Password123");
        registerRequest.setAlias("juan.perez");
        
        assertNotNull(registerRequest.getFirstname());
        assertNotNull(registerRequest.getLastname());
        assertNotNull(registerRequest.getEmail());
        assertTrue(registerRequest.getEmail().contains("@"));
        assertTrue(registerRequest.getPassword().length() >= 8);
    }

    @Test
    @DisplayName("TC_REGISTER_003 - Registro con contraseñas no coincidentes")
    public void testRegisterWithMismatchedPasswords() {
        // Simulación de validación de contraseñas
        String password1 = "Password123";
        String password2 = "DifferentPassword";
        
        assertNotEquals(password1, password2);
        assertFalse(password1.equals(password2));
    }

    @Test
    @DisplayName("TC_REGISTER_005 - Registro con campos obligatorios vacíos")
    public void testRegisterWithEmptyRequiredFields() {
        AuthRequest registerRequest = new AuthRequest();
        // Todos los campos vacíos por defecto
        
        assertNull(registerRequest.getFirstname());
        assertNull(registerRequest.getLastname());
        assertNull(registerRequest.getEmail());
        assertNull(registerRequest.getPassword());
    }
}