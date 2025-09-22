package com.dhmoney.service;

import com.dhmoney.dto.UserResponse;
import com.dhmoney.entity.User;
import com.dhmoney.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private UserService userService;
    
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFirstname("Juan");
        user.setLastname("Pérez");
        user.setEmail("juan@test.com");
        user.setDni("12345678");
        user.setPhone("1234567890");
        user.setPassword("encodedPassword");
    }

    @Test
    void getUserById_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        
        // When
        UserResponse response = userService.getUserById(1L);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Juan", response.getFirstName());
        assertEquals("Pérez", response.getLastName());
        assertEquals("juan@test.com", response.getEmail());
        assertEquals("12345678", response.getDni());
        assertEquals("1234567890", response.getPhone());
        
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_UserNotFound() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> userService.getUserById(1L));
        assertEquals("User not found", exception.getMessage());
        
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_WithDifferentUser() {
        // Given
        User differentUser = new User();
        differentUser.setId(2L);
        differentUser.setFirstname("Maria");
        differentUser.setLastname("Garcia");
        differentUser.setEmail("maria@test.com");
        differentUser.setDni("87654321");
        differentUser.setPhone("0987654321");
        
        when(userRepository.findById(2L)).thenReturn(Optional.of(differentUser));
        
        // When
        UserResponse response = userService.getUserById(2L);
        
        // Then
        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals("Maria", response.getFirstName());
        assertEquals("Garcia", response.getLastName());
        assertEquals("maria@test.com", response.getEmail());
        assertEquals("87654321", response.getDni());
        assertEquals("0987654321", response.getPhone());
    }

    @Test
    void getUserById_WithNullValues() {
        // Given
        User userWithNulls = new User();
        userWithNulls.setId(3L);
        userWithNulls.setFirstname(null);
        userWithNulls.setLastname(null);
        userWithNulls.setEmail("test@test.com");
        userWithNulls.setDni(null);
        userWithNulls.setPhone(null);
        
        when(userRepository.findById(3L)).thenReturn(Optional.of(userWithNulls));
        
        // When
        UserResponse response = userService.getUserById(3L);
        
        // Then
        assertNotNull(response);
        assertEquals(3L, response.getId());
        assertNull(response.getFirstName());
        assertNull(response.getLastName());
        assertEquals("test@test.com", response.getEmail());
        assertNull(response.getDni());
        assertNull(response.getPhone());
    }

    @Test
    void getUserById_VerifyRepositoryInteraction() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        // When
        userService.getUserById(userId);
        
        // Then
        verify(userRepository, times(1)).findById(userId);
        verifyNoMoreInteractions(userRepository);
    }
}