package com.example.my_cashbacks_bot.service.manager.cards;

import com.example.my_cashbacks_bot.service.CardService;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.factory.KeyboardFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.List;

import static com.example.my_cashbacks_bot.service.data.CallbackData.BACK_TO_CARDS;

@Component
@RequiredArgsConstructor
public class CardDeletionManager {
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardFactory keyboardFactory;
    private final CardService cardService;

    public BotApiMethod<?> handleCardDeletion(CallbackQuery callbackQuery, Long cardId) {
        try {
            cardService.deleteCard(cardId);
            return answerMethodFactory.getEditMessageText(
                    callbackQuery,
                    "Карта успешно удалена!",
                    keyboardFactory.getInlineKeyboard(
                            List.of("⬅️ Назад к картам"),
                            List.of(1),
                            List.of(BACK_TO_CARDS)
                    )
            );
        } catch (Exception e) {
            return answerMethodFactory.getEditMessageText(
                    callbackQuery,
                    "Ошибка при удалении карты: " + e.getMessage(),
                    keyboardFactory.getInlineKeyboard(
                            List.of("⬅️ Назад к картам"),
                            List.of(1),
                            List.of(BACK_TO_CARDS)
                    )
            );
        }
    }
}