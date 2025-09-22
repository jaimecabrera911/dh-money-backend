package com.dhmoney.controller;

import com.dhmoney.config.JwtAuthenticationFilter;
import com.dhmoney.config.TestSecurityConfig;
import com.dhmoney.dto.AuthRequest;
import com.dhmoney.dto.AuthResponse;
import com.dhmoney.dto.LoginRequest;
import com.dhmoney.dto.LogoutResponse;
import com.dhmoney.dto.RegisterResponse;
import com.dhmoney.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
@Import(TestSecurityConfig.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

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
    void register_Success() throws Exception {
        // Given
        when(authService.register(any(AuthRequest.class))).thenReturn(registerResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account_id").value(1L))
                .andExpect(jsonPath("$.email").value("juan@test.com"))
                .andExpect(jsonPath("$.user_id").value(1L));

        verify(authService).register(any(AuthRequest.class));
    }

    @Test
    void register_InvalidRequest() throws Exception {
        // Given
        AuthRequest invalidRequest = new AuthRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(AuthRequest.class));
    }

    @Test
    void register_ServiceThrowsException() throws Exception {
        // Given
        when(authService.register(any(AuthRequest.class)))
                .thenThrow(new RuntimeException("Email already exists"));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isInternalServerError());

        verify(authService).register(any(AuthRequest.class));
    }

    @Test
    void login_Success() throws Exception {
        // Given
        String token = "jwt-token-123";
        when(authService.authenticate(any(LoginRequest.class))).thenReturn(token);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(token));

        verify(authService).authenticate(any(LoginRequest.class));
    }

    @Test
    void login_InvalidCredentials() throws Exception {
        // Given
        when(authService.authenticate(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isInternalServerError());

        verify(authService).authenticate(any(LoginRequest.class));
    }

    @Test
    void login_InvalidRequest() throws Exception {
        // Given
        LoginRequest invalidRequest = new LoginRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).authenticate(any(LoginRequest.class));
    }

    @Test
    void logout_Success() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout successful"))
                .andExpect(jsonPath("$.token").value("valid-token"));
    }

    @Test
    void logout_MissingAuthorizationHeader() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logout_InvalidAuthorizationHeader() throws Exception {
        // When & Then - The controller doesn't validate header format, so it returns 200 OK
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "InvalidHeader"))
                .andExpect(status().isOk());
    }

    @Test
    void register_WithInvalidEmail() throws Exception {
        // Given
        authRequest.setEmail("invalid-email");

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(AuthRequest.class));
    }

    @Test
    void register_WithEmptyFields() throws Exception {
        // Given
        authRequest.setFirstname("");
        authRequest.setLastname("");
        authRequest.setDni("");

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(AuthRequest.class));
    }

    @Test
    void login_WithEmptyFields() throws Exception {
        // Given
        loginRequest.setEmail("");
        loginRequest.setPassword("");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).authenticate(any(LoginRequest.class));
    }
}