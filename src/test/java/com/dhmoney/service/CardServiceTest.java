package com.dhmoney.service;

import com.dhmoney.dto.CardRequest;
import com.dhmoney.dto.CardResponse;
import com.dhmoney.entity.Card;
import com.dhmoney.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    
    @InjectMocks
    private CardService cardService;
    
    private CardRequest cardRequest;
    private Card card;

    @BeforeEach
    void setUp() {
        cardRequest = new CardRequest();
        cardRequest.setNumberId(1234567890);
        cardRequest.setFirstLastName("Juan Perez");
        cardRequest.setCod(123);
        cardRequest.setExpirationDate("12/25");
        
        card = new Card();
        card.setId(1L);
        card.setAccountId(1L);
        card.setNumberId(1234567890);
        card.setFirstLastName("Juan Perez");
        card.setCod(123);
        card.setExpirationDate("12/25");
    }

    @Test
    void createCard_Success() {
        // Given
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        
        // When
        CardResponse response = cardService.createCard(1L, cardRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getAccountId());
        assertEquals(1234567890, response.getNumberId());
        assertEquals("Juan Perez", response.getFirstLastName());
        assertEquals(123, response.getCod());
        assertEquals("12/25", response.getExpirationDate());
        
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_SetsCorrectAccountId() {
        // Given
        Long accountId = 2L;
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        
        // When
        cardService.createCard(accountId, cardRequest);
        
        // Then
        verify(cardRepository).save(argThat(c -> c.getAccountId().equals(accountId)));
    }

    @Test
    void getCardsByAccountId_Success() {
        // Given
        List<Card> cards = Arrays.asList(card);
        when(cardRepository.findByAccountId(1L)).thenReturn(cards);
        
        // When
        List<CardResponse> responses = cardService.getCardsByAccountId(1L);
        
        // Then
        assertEquals(1, responses.size());
        CardResponse response = responses.get(0);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getAccountId());
        assertEquals(1234567890, response.getNumberId());
        assertEquals("Juan Perez", response.getFirstLastName());
        assertEquals(123, response.getCod());
        assertEquals("12/25", response.getExpirationDate());
    }

    @Test
    void getCardsByAccountId_EmptyList() {
        // Given
        when(cardRepository.findByAccountId(1L)).thenReturn(Arrays.asList());
        
        // When
        List<CardResponse> responses = cardService.getCardsByAccountId(1L);
        
        // Then
        assertTrue(responses.isEmpty());
    }

    @Test
    void getCardById_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        
        // When
        CardResponse response = cardService.getCardById(1L, 1L);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getAccountId());
        assertEquals(1234567890, response.getNumberId());
        assertEquals("Juan Perez", response.getFirstLastName());
        assertEquals(123, response.getCod());
        assertEquals("12/25", response.getExpirationDate());
    }

    @Test
    void getCardById_CardNotFound() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cardService.getCardById(1L, 1L));
        assertEquals("Card not found", exception.getMessage());
    }

    @Test
    void getCardById_CardDoesNotBelongToAccount() {
        // Given
        card.setAccountId(2L); // Different account ID
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cardService.getCardById(1L, 1L));
        assertEquals("Card does not belong to this account", exception.getMessage());
    }

    @Test
    void deleteCard_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        
        // When
        cardService.deleteCard(1L, 1L);
        
        // Then
        verify(cardRepository).deleteById(1L);
    }

    @Test
    void deleteCard_CardNotFound() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cardService.deleteCard(1L, 1L));
        assertEquals("Card not found", exception.getMessage());
        
        verify(cardRepository, never()).deleteById(any());
    }

    @Test
    void deleteCard_CardDoesNotBelongToAccount() {
        // Given
        card.setAccountId(2L); // Different account ID
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> cardService.deleteCard(1L, 1L));
        assertEquals("Card does not belong to this account", exception.getMessage());
        
        verify(cardRepository, never()).deleteById(any());
    }

    @Test
    void createCard_WithAllFields() {
        // Given
        CardRequest fullRequest = new CardRequest();
        fullRequest.setNumberId(987654321);
        fullRequest.setFirstLastName("Maria Garcia");
        fullRequest.setCod(456);
        fullRequest.setExpirationDate("06/27");
        
        Card savedCard = new Card();
        savedCard.setId(2L);
        savedCard.setAccountId(1L);
        savedCard.setNumberId(987654321);
        savedCard.setFirstLastName("Maria Garcia");
        savedCard.setCod(456);
        savedCard.setExpirationDate("06/27");
        
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);
        
        // When
        CardResponse response = cardService.createCard(1L, fullRequest);
        
        // Then
        assertEquals(2L, response.getId());
        assertEquals(987654321, response.getNumberId());
        assertEquals("Maria Garcia", response.getFirstLastName());
        assertEquals(456, response.getCod());
        assertEquals("06/27", response.getExpirationDate());
    }
}