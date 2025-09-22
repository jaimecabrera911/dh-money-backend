package com.dhmoney.service;

import com.dhmoney.dto.AuthRequest;
import com.dhmoney.dto.LoginRequest;
import com.dhmoney.dto.RegisterResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.entity.User;
import com.dhmoney.repository.AccountRepository;
import com.dhmoney.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private AccountRepository accountRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtService jwtService;
    
    @Mock
    private AuthenticationManager authenticationManager;
    
    @Mock
    private CvuService cvuService;
    
    @InjectMocks
    private AuthService authService;
    
    private AuthRequest authRequest;
    private LoginRequest loginRequest;
    private User user;
    private Account account;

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
        
        user = new User();
        user.setId(1L);
        user.setEmail("juan@test.com");
        user.setFirstname("Juan");
        user.setLastname("Pérez");
        
        account = new Account();
        account.setId(1L);
        account.setAlias("juan.perez");
        account.setAvailableAmount(BigDecimal.ZERO);
        account.setCvu("1234567890123456789012");
        account.setUserId(1L);
    }

    @Test
    void register_Success() {
        // Given
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(cvuService.generateCvu()).thenReturn("1234567890123456789012");
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        RegisterResponse response = authService.register(authRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getAccount_id());
        assertEquals("juan@test.com", response.getEmail());
        assertEquals(1L, response.getUser_id());
        
        verify(userRepository).save(any(User.class));
        verify(accountRepository).save(any(Account.class));
        verify(passwordEncoder).encode("Password123!");
        verify(cvuService).generateCvu();
    }

    @Test
    void authenticate_Success() {
        // Given
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        
        // When
        String token = authService.authenticate(loginRequest);
        
        // Then
        assertEquals("jwt-token", token);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(user);
    }

    @Test
    void authenticate_UserNotFound() {
        // Given
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.authenticate(loginRequest));
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void authenticate_InvalidPassword() {
        // Given
        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new RuntimeException("Authentication failed"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.authenticate(loginRequest));
        assertEquals("Invalid password", exception.getMessage());
    }
}