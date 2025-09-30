package com.example.my_cashbacks_bot.service.manager.cards;

import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.model.user.Action;
import com.example.my_cashbacks_bot.service.CardService;
import com.example.my_cashbacks_bot.service.UserService;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.factory.KeyboardFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.my_cashbacks_bot.service.data.CallbackData.CARD;

@Component
@RequiredArgsConstructor
public class CardEditManager {
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardFactory keyboardFactory;
    private final UserService userService;
    private final CardService cardService;

    private final Map<Long, Long> editingCardIds = new HashMap<>();

    public BotApiMethod<?> showCardEditMenu(CallbackQuery callbackQuery, Long cardId) {
        Long chatId = callbackQuery.getMessage().getChatId();
        Card card = cardService.getCardById(cardId);

        editingCardIds.put(chatId, cardId);
        userService.updateUserAction(chatId, Action.EDITING_CASHBACKS);

        StringBuilder instructions = new StringBuilder();
        instructions.append("Введите кэшбэк-категории для карты ").append(card.getDisplayName()).append(" в формате:\n");
        instructions.append("`Категория: X%` (например: \"Кафе: 5%\")\n");
        instructions.append("Разделяйте категории переносом строки.\n\n");

        if (card.getCashbacks() != null && !card.getCashbacks().isEmpty()) {
            instructions.append("Текущие кэшбэки:\n");
            for (var cashback : card.getCashbacks()) {
                instructions.append("• ").append(cashback.getCategory())
                        .append(": ").append(cashback.getPercentage()).append("%\n");
            }
            instructions.append("\nВведите новые значения для замены:");
        }

        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                instructions.toString(),
                keyboardFactory.getInlineKeyboard(
                        List.of("⬅️ Назад"),
                        List.of(1),
                        List.of(CARD + "_" + card.getId())
                )
        );
    }

    public BotApiMethod<?> handleCashbacksInput(Message message, Long chatId) {
        String cashbacksText = message.getText();
        Long cardId = editingCardIds.get(chatId);

        if (cardId == null) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Ошибка: карта для редактирования не найдена. Начните заново.",
                    null
            );
        }

        if (!cardService.isValidCashbackFormat(cashbacksText)) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Неверный формат. Используйте формат:\nКатегория: X%\nНапример:\nКафе: 5%\nАЗС: 3%",
                    null
            );
        }

        try {
            var updatedCard = cardService.updateCardCashbacks(cardId, cashbacksText);

            editingCardIds.remove(chatId);
            userService.updateUserAction(chatId, Action.FREE);

            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Кэшбэки для карты " + updatedCard.getDisplayName() + " успешно обновлены!",
                    null
            );
        } catch (Exception e) {
            return answerMethodFactory.getSendMessage(
                    chatId,
                    "Ошибка при обновлении кэшбэков: " + e.getMessage(),
                    null
            );
        }
    }

    public void cleanup(Long chatId) {
        editingCardIds.remove(chatId);
    }
}
