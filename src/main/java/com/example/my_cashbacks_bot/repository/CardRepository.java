package com.example.my_cashbacks_bot.repository;

import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByUser(User user);
}
