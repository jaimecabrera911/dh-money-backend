package com.dhmoney.controller;

import com.dhmoney.config.JwtAuthenticationFilter;
import com.dhmoney.config.TestSecurityConfig;
import com.dhmoney.dto.UserResponse;
import com.dhmoney.service.UserService;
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
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
@Import(TestSecurityConfig.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        userResponse = new UserResponse(1L, "Juan", "Pérez", "juan@test.com", "12345678", "1234567890");
    }

    @Test
    void getUserById_Success() throws Exception {
        // Given
        when(userService.getUserById(1L)).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.lastName").value("Pérez"))
                .andExpect(jsonPath("$.email").value("juan@test.com"))
                .andExpect(jsonPath("$.dni").value("12345678"))
                .andExpect(jsonPath("$.phone").value("1234567890"));

        verify(userService).getUserById(1L);
    }

    @Test
    void getUserById_UserNotFound() throws Exception {
        // Given
        when(userService.getUserById(999L))
                .thenThrow(new RuntimeException("User not found"));

        // When & Then
        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound());

        verify(userService).getUserById(999L);
    }

    @Test
    void getUserById_WithDifferentUser() throws Exception {
        // Given
        UserResponse differentUser = new UserResponse(2L, "Maria", "Garcia", "maria@test.com", "87654321", "0987654321");
        when(userService.getUserById(2L)).thenReturn(differentUser);

        // When & Then
        mockMvc.perform(get("/api/users/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.firstName").value("Maria"))
                .andExpect(jsonPath("$.lastName").value("Garcia"))
                .andExpect(jsonPath("$.email").value("maria@test.com"))
                .andExpect(jsonPath("$.dni").value("87654321"))
                .andExpect(jsonPath("$.phone").value("0987654321"));

        verify(userService).getUserById(2L);
    }

    @Test
    void getUserById_WithNullValues() throws Exception {
        // Given
        UserResponse userWithNulls = new UserResponse(3L, null, null, "test@test.com", null, null);
        when(userService.getUserById(3L)).thenReturn(userWithNulls);

        // When & Then
        mockMvc.perform(get("/api/users/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3L))
                .andExpect(jsonPath("$.firstName").doesNotExist())
                .andExpect(jsonPath("$.lastName").doesNotExist())
                .andExpect(jsonPath("$.email").value("test@test.com"))
                .andExpect(jsonPath("$.dni").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist());

        verify(userService).getUserById(3L);
    }

    @Test
    void getUserById_ServiceThrowsException() throws Exception {
        // Given
        when(userService.getUserById(1L))
                .thenThrow(new RuntimeException("Database connection error"));

        // When & Then
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isInternalServerError());

        verify(userService).getUserById(1L);
    }

    @Test
    void getUserById_InvalidPathVariable() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/users/invalid"))
                .andExpect(status().isInternalServerError());

        verify(userService, never()).getUserById(any());
    }
}