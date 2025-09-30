package com.example.my_cashbacks_bot.service;

import com.example.my_cashbacks_bot.exception.ResourceNotFoundException;
import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.model.Cashback;
import com.example.my_cashbacks_bot.model.user.User;
import com.example.my_cashbacks_bot.repository.CardRepository;
import com.example.my_cashbacks_bot.repository.CashbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository cardRepository;
    private final CashbackRepository cashbackRepository;
    private final UserService userService;
    private final ValidationService validationService;

    @Transactional(readOnly = true)
    public List<Card> getUserCards(Long userId) {
        User user = userService.getUserEntity(userId);
        return cardRepository.findByUser(user);
    }

    @Transactional(readOnly = true)
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Card getCardById(Long id) {
        return getCardEntity(id);
    }

    @Transactional
    public Card createCard(Long userId, String name, String lastFourDigits) {
        validationService.validateCard(name, lastFourDigits);

        User user = userService.getUserEntity(userId);

        Card card = Card.builder()
                .name(name)
                .lastFourDigits(lastFourDigits)
                .user(user)
                .build();

        return cardRepository.save(card);
    }

    @Transactional
    public Card updateCardCashbacks(Long cardId, String cashbacksText) {
        validationService.validateCashbackText(cashbacksText);

        Card card = getCardEntity(cardId);
        return updateCardCashbacksInternal(card, cashbacksText);
    }

    @Transactional
    public void deleteCard(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new ResourceNotFoundException("Card", "id", cardId);
        }
        cardRepository.deleteById(cardId);
    }

    public boolean isValidCashbackFormat(String text) {
        return validationService.isValidCashbackFormat(text);
    }

    private Card getCardEntity(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", id));
    }

    @Transactional
    Card updateCardCashbacksInternal(Card card, String cashbacksText) {
        cashbackRepository.deleteAll(card.getCashbacks());
        card.getCashbacks().clear();

        if (cashbacksText != null && !cashbacksText.trim().isEmpty()) {
            String[] lines = cashbacksText.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (!line.isEmpty()) {
                    if (validationService.isValidCashbackLine(line)) {
                        String[] parts = line.split(":");
                        String category = parts[0].trim();
                        int percentage = Integer.parseInt(parts[1].replace("%", "").trim());

                        validationService.validateCashback(category, percentage);

                        Cashback cashback = Cashback.builder()
                                .category(category)
                                .percentage(percentage)
                                .card(card)
                                .build();

                        cashbackRepository.save(cashback);
                        card.getCashbacks().add(cashback);
                    }
                }
            }
        }
        return cardRepository.save(card);
    }
}