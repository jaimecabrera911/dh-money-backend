package com.dhmoney.service;

import com.dhmoney.dto.CardRequest;
import com.dhmoney.dto.CardResponse;
import com.dhmoney.entity.Card;
import com.dhmoney.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {
    
    private final CardRepository cardRepository;
    
    public CardResponse createCard(Long accountId, CardRequest request) {
        Card card = new Card();
        card.setAccountId(accountId);
        card.setNumberId(request.getNumberId());
        card.setFirstLastName(request.getFirstLastName());
        card.setCod(request.getCod());
        card.setExpirationDate(request.getExpirationDate());
        
        card = cardRepository.save(card);
        
        return new CardResponse(
                card.getId(),
                card.getAccountId(),
                card.getNumberId(),
                card.getFirstLastName(),
                card.getCod(),
                card.getExpirationDate()
        );
    }
    
    public List<CardResponse> getCardsByAccountId(Long accountId) {
        List<Card> cards = cardRepository.findByAccountId(accountId);
        return cards.stream()
                .map(card -> new CardResponse(
                        card.getId(),
                        card.getAccountId(),
                        card.getNumberId(),
                        card.getFirstLastName(),
                        card.getCod(),
                        card.getExpirationDate()
                ))
                .collect(Collectors.toList());
    }
    
    public CardResponse getCardById(Long accountId, Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        
        if (!card.getAccountId().equals(accountId)) {
            throw new RuntimeException("Card does not belong to this account");
        }
        
        return new CardResponse(
                card.getId(),
                card.getAccountId(),
                card.getNumberId(),
                card.getFirstLastName(),
                card.getCod(),
                card.getExpirationDate()
        );
    }
    
    public void deleteCard(Long accountId, Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        
        if (!card.getAccountId().equals(accountId)) {
            throw new RuntimeException("Card does not belong to this account");
        }
        
        cardRepository.deleteById(cardId);
    }
}