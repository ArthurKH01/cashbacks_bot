package com.example.my_cashbacks_bot.service.manager.start;

import com.example.my_cashbacks_bot.model.user.User;
import com.example.my_cashbacks_bot.repository.UserRepository;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.factory.KeyboardFactory;
import com.example.my_cashbacks_bot.service.manager.AbstractManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;

import static com.example.my_cashbacks_bot.service.data.CallbackData.*;
import static com.example.my_cashbacks_bot.service.data.Command.PROFILE;

@Component
@RequiredArgsConstructor
public class StartManager extends AbstractManager {
    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;
    final UserRepository userRepository;

    @Override
    public SendMessage answerCommand(Message message, Bot bot) {
        Long chatId = message.getChatId();
        userRepository.findById(chatId)
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .chatId(chatId)
                            .userName(message.getFrom().getUserName())
                            .firstName(message.getFrom().getFirstName())
                            .lastName(message.getFrom().getLastName())
                            .build();
                    return userRepository.save(newUser);
                });
        return showMainMenu(message);
    }

    @Override
    public BotApiMethod<?> answerMessage(Message message, Bot bot) {
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        return showMainMenu(callbackQuery);
    }

    private SendMessage showMainMenu(Message message) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                """
                        💳 *Добро пожаловать в Cashback Bot!*
                        
                        Управляйте вашими картами и кэшбэками в одном месте.
                        
                        *Основные функции:*
                        • 💳 Мои карты - управление картами
                        • 👤 Профиль - информация о пользователе
                        • ❓ Помощь - инструкция по использованию
                        
                        Выберите раздел:""",
                keyboardFactory.getInlineKeyboard(
                        List.of("💳 Мои карты", "👤 Профиль", "❓ Помощь"),
                        List.of(2, 1),
                        List.of(MY_CARDS, PROFILE, FEEDBACK)
                )
        );
    }

    private BotApiMethod<?> showMainMenu(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                """
                        💳 *Добро пожаловать в Cashback Bot!*
                        
                        Управляйте вашими картами и кэшбэками в одном месте.
                        
                        *Основные функции:*
                        • 💳 Мои карты - управление картами
                        • 👤 Профиль - информация о пользователе
                        • ❓ Помощь - инструкция по использованию
                        
                        Выберите раздел:""",
                keyboardFactory.getInlineKeyboard(
                        List.of("💳 Мои карты", "👤 Профиль", "❓ Помощь"),
                        List.of(2, 1),
                        List.of(MY_CARDS, PROFILE, HELP)
                )
        );
    }
}
