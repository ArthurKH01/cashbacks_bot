package com.example.my_cashbacks_bot.service;

import com.example.my_cashbacks_bot.exception.ResourceNotFoundException;
import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.model.Cashback;
import com.example.my_cashbacks_bot.repository.CardRepository;
import com.example.my_cashbacks_bot.repository.CashbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CashbackService {
    private final CashbackRepository cashbackRepository;
    private final CardRepository cardRepository;
    private final ValidationService validationService;

    public List<Cashback> getAllCashbacks() {
        return cashbackRepository.findAll();
    }

    public Cashback getCashbackById(Long id) {
        return getCashbackEntity(id);
    }

    public List<Cashback> getCashbacksByCardId(Long cardId) {
        return cashbackRepository.findByCardId(cardId);
    }

    @Transactional
    public Cashback createCashback(String category, Integer percentage, Long cardId) {
        validationService.validateCashback(category, percentage);

        Card card = getCardEntity(cardId);

        Cashback cashback = Cashback.builder()
                .category(category)
                .percentage(percentage)
                .card(card)
                .build();

        return cashbackRepository.save(cashback);
    }

    @Transactional
    public Cashback updateCashback(Long id, String category, Integer percentage) {
        validationService.validateCashback(category, percentage);

        Cashback cashback = getCashbackEntity(id);

        cashback.setCategory(category);
        cashback.setPercentage(percentage);

        return cashbackRepository.save(cashback);
    }

    @Transactional
    public void deleteCashback(Long id) {
        if (!cashbackRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cashback", "id", id);
        }
        cashbackRepository.deleteById(id);
    }

    @Transactional
    public void deleteCashbacksByCardId(Long cardId) {
        List<Cashback> cashbacks = cashbackRepository.findByCardId(cardId);
        cashbackRepository.deleteAll(cashbacks);
    }

    private Card getCardEntity(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", id));
    }

    public Cashback getCashbackEntity(Long id) {
        return cashbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cashback", "id", id));
    }

    public boolean cashbackExists(Long id) {
        return cashbackRepository.existsById(id);
    }

    public long countCashbacksByCard(Long cardId) {
        return cashbackRepository.findByCardId(cardId).size();
    }
}
