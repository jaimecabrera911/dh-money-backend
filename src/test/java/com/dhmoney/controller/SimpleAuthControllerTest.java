package com.dhmoney.controller;

import com.dhmoney.dto.AuthRequest;
import com.dhmoney.dto.AuthResponse;
import com.dhmoney.dto.LoginRequest;
import com.dhmoney.dto.LogoutResponse;
import com.dhmoney.dto.RegisterResponse;
import com.dhmoney.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimpleAuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private AuthRequest authRequest;
    private LoginRequest loginRequest;
    private RegisterResponse registerResponse;

    @BeforeEach
    void setUp() {
        authRequest = new AuthRequest();
        authRequest.setFirstname("Juan");
        authRequest.setLastname("Pérez");
        authRequest.setDni("12345678");
        authRequest.setEmail("juan@test.com");
        authRequest.setPhone("1234567890");
        authRequest.setPassword("Password123!");
        authRequest.setAlias("juan.perez");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("juan@test.com");
        loginRequest.setPassword("Password123!");

        registerResponse = new RegisterResponse(1L, "juan@test.com", 1L);
    }

    @Test
    void register_Success() {
        // Given
        when(authService.register(any(AuthRequest.class))).thenReturn(registerResponse);

        // When
        ResponseEntity<RegisterResponse> response = authController.register(authRequest);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getAccount_id());
        assertEquals("juan@test.com", response.getBody().getEmail());
        assertEquals(1L, response.getBody().getUser_id());
        verify(authService).register(authRequest);
    }

    @Test
    void register_ServiceThrowsException() {
        // Given
        when(authService.register(any(AuthRequest.class)))
                .thenThrow(new RuntimeException("Email already exists"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            authController.register(authRequest);
        });
        verify(authService).register(authRequest);
    }

    @Test
    void login_Success() {
        // Given
        String token = "jwt-token-123";
        when(authService.authenticate(any(LoginRequest.class))).thenReturn(token);

        // When
        ResponseEntity<AuthResponse> response = authController.login(loginRequest);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(token, response.getBody().getToken());
        verify(authService).authenticate(loginRequest);
    }

    @Test
    void login_InvalidCredentials() {
        // Given
        when(authService.authenticate(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            authController.login(loginRequest);
        });
        verify(authService).authenticate(loginRequest);
    }

    @Test
    void logout_Success() {
        // Given
        String authHeader = "Bearer valid-token";

        // When
        ResponseEntity<LogoutResponse> response = authController.logout(authHeader);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Logout successful", response.getBody().getMessage());
        assertEquals("valid-token", response.getBody().getToken());
    }

    @Test
    void logout_MissingAuthorizationHeader() {
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            authController.logout(null);
        });
    }

    @Test
    void logout_InvalidAuthorizationHeader() {
        // Given
        String invalidHeader = "Short"; // Header with less than 7 characters

        // When & Then
        assertThrows(StringIndexOutOfBoundsException.class, () -> {
            authController.logout(invalidHeader);
        });
    }

    @Test
    void register_WithNullRequest() {
        // Given
        when(authService.register(null)).thenReturn(registerResponse);

        // When
        ResponseEntity<RegisterResponse> response = authController.register(null);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(authService).register(null);
    }

    @Test
    void login_WithNullRequest() {
        // Given
        when(authService.authenticate(null)).thenReturn("token");

        // When
        ResponseEntity<AuthResponse> response = authController.login(null);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(authService).authenticate(null);
    }

    @Test
    void logout_WithEmptyToken() {
        // Given
        String emptyHeader = "Bearer ";

        // When
        ResponseEntity<LogoutResponse> response = authController.logout(emptyHeader);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Logout successful", response.getBody().getMessage());
        assertEquals("", response.getBody().getToken()); // "Bearer ".substring(7) = ""
    }

    @Test
    void register_ServiceReturnsNull() {
        // Given
        when(authService.register(any(AuthRequest.class))).thenReturn(null);

        // When
        ResponseEntity<RegisterResponse> response = authController.register(authRequest);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(authService).register(authRequest);
    }

    @Test
    void login_ServiceReturnsNull() {
        // Given
        when(authService.authenticate(any(LoginRequest.class))).thenReturn(null);

        // When
        ResponseEntity<AuthResponse> response = authController.login(loginRequest);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getToken());
        verify(authService).authenticate(loginRequest);
    }
}