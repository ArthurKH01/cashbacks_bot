package com.example.my_cashbacks_bot.service;

import com.example.my_cashbacks_bot.service.handler.CallbackQueryHandler;
import com.example.my_cashbacks_bot.service.handler.CommandHandler;
import com.example.my_cashbacks_bot.service.handler.MessageHandler;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

@Service
@Slf4j
@RequiredArgsConstructor
public class UpdateDispatcher {
    final MessageHandler messageHandler;
    final CallbackQueryHandler callbackQueryHandler;
    final CommandHandler commandHandler;

    public BotApiMethod<?> distribute(Update update, Bot bot) {
        if (update.hasCallbackQuery()) {
            return callbackQueryHandler.answer(update.getCallbackQuery(), bot);
        }
        if (update.hasMessage()) {
            Message message = update.getMessage();
            if (message.hasText()) {
                if (message.getText().charAt(0) == '/') {
                    return commandHandler.answer(message, bot);
                }
            }
            return messageHandler.answer(message, bot);
        }
        log.info("Unsupported update: {}", update);
        return null;
    }
}
