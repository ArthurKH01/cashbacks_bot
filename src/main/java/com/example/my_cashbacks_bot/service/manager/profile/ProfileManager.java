package com.example.my_cashbacks_bot.service.manager.profile;

import com.example.my_cashbacks_bot.repository.UserRepository;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.manager.AbstractManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

@Component
@RequiredArgsConstructor
public class ProfileManager extends AbstractManager {
    final AnswerMethodFactory answerMethodFactory;
    final UserRepository userRepository;

    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot Bot) {
        return showProfile(message);
    }

    @Override
    public BotApiMethod<?> answerMessage(Message message, Bot bot) {
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        return null;
    }

    private BotApiMethod<?> showProfile(Message message) {
        Long chatId = message.getChatId();
        StringBuilder text = new StringBuilder("👤 Профиль\n\n");
        var user = userRepository.findById(chatId).orElseThrow();

        if (user.getUserName() != null) {
            text.append("👤 Имя пользователя: @").append(user.getUserName()).append("\n");
        }
        if (user.getFirstName() != null) {
            text.append("👤 Имя: ").append(user.getFirstName()).append("\n");
        }
        if (user.getLastName() != null) {
            text.append("👤 Фамилия: ").append(user.getLastName()).append("\n");
        }
        text.append("🎯 Роль: ").append(user.getRole().name()).append("\n");
        text.append("📅 Зарегистрирован: ").append(user.getRegisteredAt().toLocalDate());

        return answerMethodFactory.getSendMessage(
                chatId,
                text.toString(),
                null
        );
    }
}