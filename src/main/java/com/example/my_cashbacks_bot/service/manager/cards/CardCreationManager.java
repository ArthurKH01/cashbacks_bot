package com.example.my_cashbacks_bot.service.manager.cards;

import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.model.user.Action;
import com.example.my_cashbacks_bot.service.CardService;
import com.example.my_cashbacks_bot.service.UserService;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CardCreationManager {
    private final AnswerMethodFactory answerMethodFactory;
    private final UserService userService;
    private final CardService cardService;

    private final Map<Long, String> tempCardNames = new HashMap<>();

    public BotApiMethod<?> startCardCreation(Long chatId) {
        userService.updateUserAction(chatId, Action.AWAITING_CARD_NAME);
        tempCardNames.remove(chatId);

        return answerMethodFactory.getSendMessage(
                chatId,
                "Введите название карты (например: Tinkoff Black):",
                null
        );
    }

    public BotApiMethod<?> handleCardNameInput(Message message, Long chatId) {
        String cardName = message.getText().trim();

        if (cardName.isEmpty() || cardName.length() > 100) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Название карты не может быть пустым или длиннее 100 символов. Введите снова:",
                    null
            );
        }

        tempCardNames.put(chatId, cardName);
        userService.updateUserAction(chatId, Action.AWAITING_CARD_DIGITS);

        return answerMethodFactory.getSendMessage(
                chatId,
                "Введите последние 4 цифры карты (например: 5678):",
                null
        );
    }

    public BotApiMethod<?> handleCardDigitsInput(Message message, Long chatId) {
        String digits = message.getText().trim();

        if (!digits.matches("\\d{4}")) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Неверный формат. Введите ровно 4 цифры:",
                    null
            );
        }

        String cardName = tempCardNames.get(chatId);
        if (cardName == null) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Ошибка: данные карты потеряны. Начните заново.",
                    null
            );
        }

        try {
            Card card = cardService.createCard(chatId, cardName, digits);

            tempCardNames.remove(chatId);
            userService.updateUserAction(chatId, Action.FREE);

            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Карта " + card.getDisplayName() + " успешно добавлена!",
                    null
            );
        } catch (Exception e) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Ошибка при создании карты: " + e.getMessage(),
                    null
            );
        }
    }

    public void cleanup(Long chatId) {
        tempCardNames.remove(chatId);
    }
}
