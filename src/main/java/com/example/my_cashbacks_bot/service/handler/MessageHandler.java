package com.example.my_cashbacks_bot.service.handler;

import com.example.my_cashbacks_bot.model.user.Action;
import com.example.my_cashbacks_bot.model.user.User;
import com.example.my_cashbacks_bot.repository.UserRepository;
import com.example.my_cashbacks_bot.service.manager.cards.CardsManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

@Service
@RequiredArgsConstructor
public class MessageHandler {
    final CardsManager cardsManager;

    public BotApiMethod<?> answer(Message message, Bot bot){
        return cardsManager.answerMessage(message, bot);
    }
}
