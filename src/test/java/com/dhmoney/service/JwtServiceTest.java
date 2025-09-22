package com.dhmoney.service;

import com.dhmoney.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private JwtService jwtService;
    private User user;
    private String secretKey = "mySecretKeyForTestingPurposesOnly1234567890";
    private long jwtExpiration = 86400000; // 24 hours

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", secretKey);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", jwtExpiration);
        
        user = new User();
        user.setId(1L);
        user.setEmail("juan@test.com");
        user.setFirstname("Juan");
        user.setLastname("Pérez");
    }

    @Test
    void generateToken_Success() {
        // When
        String token = jwtService.generateToken(user);
        
        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts
    }

    @Test
    void extractUsername_Success() {
        // Given
        String token = jwtService.generateToken(user);
        
        // When
        String username = jwtService.extractUsername(token);
        
        // Then
        assertEquals("juan@test.com", username);
    }

    @Test
    void extractUserId_Success() {
        // Given
        String token = jwtService.generateToken(user);
        
        // When
        Long userId = jwtService.extractUserId(token);
        
        // Then
        assertEquals(1L, userId);
    }

    @Test
    void extractEmail_Success() {
        // Given
        String token = jwtService.generateToken(user);
        
        // When
        String email = jwtService.extractEmail(token);
        
        // Then
        assertEquals("juan@test.com", email);
    }

    @Test
    void isTokenValid_ValidToken() {
        // Given
        String token = jwtService.generateToken(user);
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("juan@test.com");
        
        // When
        boolean isValid = jwtService.isTokenValid(token, userDetails);
        
        // Then
        assertTrue(isValid);
    }

    @Test
    void isTokenValid_InvalidUsername() {
        // Given
        String token = jwtService.generateToken(user);
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("different@test.com");
        
        // When
        boolean isValid = jwtService.isTokenValid(token, userDetails);
        
        // Then
        assertFalse(isValid);
    }

    @Test
    void isTokenValid_ExpiredToken() {
        // Given - Create a token that will be expired
        String expiredToken = "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsImVtYWlsIjoianVhbkB0ZXN0LmNvbSIsInN1YiI6Imp1YW5AdGVzdC5jb20iLCJpYXQiOjE2MDk0NTkyMDAsImV4cCI6MTYwOTQ1OTIwMX0.invalid";
        UserDetails userDetails = mock(UserDetails.class);
        
        // When & Then - Should handle expired token gracefully
        try {
            boolean isValid = jwtService.isTokenValid(expiredToken, userDetails);
            assertFalse(isValid);
        } catch (Exception e) {
            // Expected behavior for expired/invalid token
            assertNotNull(e);
        }
    }

    @Test
    void extractClaim_Success() {
        // Given
        String token = jwtService.generateToken(user);
        
        // When
        Date issuedAt = jwtService.extractClaim(token, Claims::getIssuedAt);
        
        // Then
        assertNotNull(issuedAt);
        assertTrue(issuedAt.before(new Date()) || issuedAt.equals(new Date()));
    }

    @Test
    void generateToken_WithDifferentUser() {
        // Given
        User differentUser = new User();
        differentUser.setId(2L);
        differentUser.setEmail("maria@test.com");
        
        // When
        String token = jwtService.generateToken(differentUser);
        
        // Then
        assertNotNull(token);
        assertEquals("maria@test.com", jwtService.extractUsername(token));
        assertEquals(2L, jwtService.extractUserId(token));
        assertEquals("maria@test.com", jwtService.extractEmail(token));
    }

    @Test
    void extractAllClaims_ContainsExpectedClaims() {
        // Given
        String token = jwtService.generateToken(user);
        
        // When
        String subject = jwtService.extractUsername(token);
        Long userId = jwtService.extractUserId(token);
        String email = jwtService.extractEmail(token);
        
        // Then
        assertEquals("juan@test.com", subject);
        assertEquals(1L, userId);
        assertEquals("juan@test.com", email);
    }

    @Test
    void generateToken_TokenStructure() {
        // When
        String token = jwtService.generateToken(user);
        
        // Then
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length); // Header, Payload, Signature
        
        // Verify we can parse it back
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        assertEquals("juan@test.com", claims.getSubject());
        assertEquals(1L, claims.get("userId", Long.class));
        assertEquals("juan@test.com", claims.get("email", String.class));
    }

    @Test
    void isTokenValid_NullUserDetails() {
        // Given
        String token = jwtService.generateToken(user);
        
        // When & Then
        assertThrows(NullPointerException.class, 
            () -> jwtService.isTokenValid(token, null));
    }
}