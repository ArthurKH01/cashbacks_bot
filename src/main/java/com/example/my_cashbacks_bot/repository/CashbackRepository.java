package com.example.my_cashbacks_bot.repository;

import com.example.my_cashbacks_bot.model.Cashback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CashbackRepository extends JpaRepository<Cashback, Long> {
    List<Cashback> findByCardId(Long cardId);
}