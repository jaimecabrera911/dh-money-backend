package com.dhmoney.controller;

import com.dhmoney.dto.UserResponse;
import com.dhmoney.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimpleUserControllerTest {

    @Mock
    private UserService userService;
    
    @InjectMocks
    private UserController userController;
    
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        userResponse = new UserResponse(1L, "Juan", "Pérez", "juan@test.com", "12345678", "1234567890");
    }

    @Test
    void getUserById_Success() {
        // Given
        when(userService.getUserById(1L)).thenReturn(userResponse);
        
        // When
        ResponseEntity<UserResponse> response = userController.getUserById(1L);
        
        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Juan", response.getBody().getFirstName());
        assertEquals("juan@test.com", response.getBody().getEmail());
        
        verify(userService).getUserById(1L);
    }

    @Test
    void getUserById_UserNotFound() {
        // Given
        when(userService.getUserById(999L))
                .thenThrow(new RuntimeException("User not found"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> userController.getUserById(999L));
        assertEquals("User not found", exception.getMessage());
        
        verify(userService).getUserById(999L);
    }
}