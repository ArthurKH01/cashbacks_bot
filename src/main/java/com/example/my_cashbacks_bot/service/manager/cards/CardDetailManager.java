package com.example.my_cashbacks_bot.service.manager.cards;

import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.service.CardService;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.factory.KeyboardFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.List;

import static com.example.my_cashbacks_bot.service.data.CallbackData.*;

@Component
@RequiredArgsConstructor
public class CardDetailManager {
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardFactory keyboardFactory;
    private final CardService cardService;

    public BotApiMethod<?> showCardDetails(CallbackQuery callbackQuery, Long cardId) {
        Card card = cardService.getCardById(cardId);

        StringBuilder messageText = new StringBuilder();
        messageText.append("💳 *").append(card.getDisplayName()).append("*\n\n");

        if (card.getCashbacks() == null || card.getCashbacks().isEmpty()) {
            messageText.append("Кэшбэки в этом месяце:\n*Нет добавленных кэшбэков*");
        } else {
            messageText.append("Кэшбэки в этом месяце:\n");
            for (var cashback : card.getCashbacks()) {
                messageText.append("• ").append(cashback.getCategory())
                        .append(": ").append(cashback.getPercentage()).append("%\n");
            }
        }

        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                messageText.toString(),
                keyboardFactory.getInlineKeyboard(
                        List.of("✏️ Изменить кэшбэки", "🗑️ Удалить карту", "⬅️ Назад к картам"),
                        List.of(2, 1),
                        List.of(CARD_EDIT_CASHBACK + "_" + card.getId(),
                                CARD_DELETE + "_" + card.getId(),
                                BACK_TO_CARDS)
                )
        );
    }

    public BotApiMethod<?> confirmCardDelete(CallbackQuery callbackQuery, Long cardId) {
        Card card = cardService.getCardById(cardId);

        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "Вы уверены, что хотите удалить карту " + card.getDisplayName() + "?",
                keyboardFactory.getInlineKeyboard(
                        List.of("✅ Да, удалить", "❌ Нет, отмена"),
                        List.of(2),
                        List.of("confirm_delete_" + card.getId(), CARD + "_" + card.getId())
                )
        );
    }
}
