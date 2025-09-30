package com.example.my_cashbacks_bot.controller;

import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Карты", description = "API для управления картами")
public class CardController {
    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Получить все карты")
    public ResponseEntity<List<Card>> getAllCards() {
        List<Card> cards = cardService.getAllCards();
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить карту по ID")
    public ResponseEntity<Card> getCardById(@PathVariable Long id) {
        try {
            Card card = cardService.getCardById(id);
            return ResponseEntity.ok(card);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Получить карты пользователя")
    public ResponseEntity<List<Card>> getUserCards(@PathVariable Long userId) {
        try {
            List<Card> cards = cardService.getUserCards(userId);
            return ResponseEntity.ok(cards);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "Создать новую карту")
    public ResponseEntity<Card> createCard(
            @RequestParam Long userId,
            @RequestParam String name,
            @RequestParam String lastFourDigits) {
        try {
            Card card = cardService.createCard(userId, name, lastFourDigits);
            return ResponseEntity.ok(card);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{cardId}/cashbacks")
    @Operation(summary = "Обновить кэшбэки карты")
    public ResponseEntity<Card> updateCardCashbacks(
            @PathVariable Long cardId,
            @RequestParam String cashbacksText) {
        try {
            if (!cardService.isValidCashbackFormat(cashbacksText)) {
                return ResponseEntity.badRequest().build();
            }
            Card card = cardService.updateCardCashbacks(cardId, cashbacksText);
            return ResponseEntity.ok(card);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить карту")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        try {
            cardService.deleteCard(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/validate-cashback-format")
    @Operation(summary = "Проверить формат кэшбэков")
    public ResponseEntity<Boolean> validateCashbackFormat(@RequestParam String text) {
        boolean isValid = cardService.isValidCashbackFormat(text);
        return ResponseEntity.ok(isValid);
    }
}
