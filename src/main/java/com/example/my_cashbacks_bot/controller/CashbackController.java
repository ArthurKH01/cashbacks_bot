package com.example.my_cashbacks_bot.controller;

import com.example.my_cashbacks_bot.model.Cashback;
import com.example.my_cashbacks_bot.service.CashbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cashbacks")
@RequiredArgsConstructor
@Tag(name = "Кэшбэки", description = "API для управления кэшбэками")
public class CashbackController {
    private final CashbackService cashbackService;

    @GetMapping
    @Operation(summary = "Получить все кэшбэки")
    public ResponseEntity<List<Cashback>> getAllCashbacks() {
        List<Cashback> cashbacks = cashbackService.getAllCashbacks();
        return ResponseEntity.ok(cashbacks);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить кэшбэк по ID")
    public ResponseEntity<Cashback> getCashbackById(@PathVariable Long id) {
        try {
            Cashback cashback = cashbackService.getCashbackById(id);
            return ResponseEntity.ok(cashback);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/card/{cardId}")
    @Operation(summary = "Получить кэшбэки по ID карты")
    public ResponseEntity<List<Cashback>> getCashbacksByCardId(@PathVariable Long cardId) {
        List<Cashback> cashbacks = cashbackService.getCashbacksByCardId(cardId);
        return ResponseEntity.ok(cashbacks);
    }

    @PostMapping
    @Operation(summary = "Создать новый кэшбэк")
    public ResponseEntity<Cashback> createCashback(
            @RequestParam String category,
            @RequestParam Integer percentage,
            @RequestParam Long cardId) {
        try {
            Cashback cashback = cashbackService.createCashback(category, percentage, cardId);
            return ResponseEntity.ok(cashback);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить кэшбэк")
    public ResponseEntity<Cashback> updateCashback(
            @PathVariable Long id,
            @RequestParam String category,
            @RequestParam Integer percentage) {
        try {
            Cashback cashback = cashbackService.updateCashback(id, category, percentage);
            return ResponseEntity.ok(cashback);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить кэшбэк")
    public ResponseEntity<Void> deleteCashback(@PathVariable Long id) {
        try {
            cashbackService.deleteCashback(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/card/{cardId}")
    @Operation(summary = "Удалить все кэшбэки карты")
    public ResponseEntity<Void> deleteCashbacksByCardId(@PathVariable Long cardId) {
        try {
            cashbackService.deleteCashbacksByCardId(cardId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Проверить существование кэшбэка")
    public ResponseEntity<Boolean> cashbackExists(@PathVariable Long id) {
        boolean exists = cashbackService.cashbackExists(id);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/card/{cardId}/count")
    @Operation(summary = "Получить количество кэшбэков карты")
    public ResponseEntity<Long> countCashbacksByCard(@PathVariable Long cardId) {
        long count = cashbackService.countCashbacksByCard(cardId);
        return ResponseEntity.ok(count);
    }
}