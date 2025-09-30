package com.example.my_cashbacks_bot.service.manager.cards;

import com.example.my_cashbacks_bot.model.user.Action;
import com.example.my_cashbacks_bot.service.UserService;
import com.example.my_cashbacks_bot.service.manager.AbstractManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import static com.example.my_cashbacks_bot.service.data.CallbackData.*;

@Component
@RequiredArgsConstructor
public class CardsManager extends AbstractManager {
    private final CardListManager cardListManager;
    private final CardDetailManager cardDetailManager;
    private final CardCreationManager cardCreationManager;
    private final CardEditManager cardEditManager;
    private final CardDeletionManager cardDeletionManager;
    private final UserService userService;

    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot Bot) {
        return cardListManager.showMyCardsMenu(message.getChatId());
    }

    @Override
    public BotApiMethod<?> answerMessage(Message message, Bot bot) {
        Long chatId = message.getChatId();
        Action userAction = userService.getUserAction(chatId);

        return switch (userAction) {
            case AWAITING_CARD_NAME -> cardCreationManager.handleCardNameInput(message, chatId);
            case AWAITING_CARD_DIGITS -> cardCreationManager.handleCardDigitsInput(message, chatId);
            case EDITING_CASHBACKS -> cardEditManager.handleCashbacksInput(message, chatId);
            default -> null;
        };
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        String callbackData = callbackQuery.getData();
        String[] parts = callbackData.split("_");
        Long chatId = callbackQuery.getMessage().getChatId();

        try {
            return handleCallbackByType(callbackQuery, parts, chatId);
        } finally {
            cleanupManagers(chatId);
        }
    }

    private BotApiMethod<?> handleCallbackByType(CallbackQuery callbackQuery, String[] parts, Long chatId) {
        String callbackData = callbackQuery.getData();

        if (callbackData.equals(BACK_TO_CARDS)) {
            return cardListManager.showMyCardsMenu(callbackQuery);
        } else if (callbackData.equals(MY_CARDS_ADD)) {
            return cardCreationManager.startCardCreation(chatId);
        } else if (callbackData.startsWith(CARD)) {
            return handleCardCallback(callbackQuery, parts);
        } else if (callbackData.startsWith("confirm_delete_")) {
            Long cardId = Long.parseLong(parts[2]);
            return cardDeletionManager.handleCardDeletion(callbackQuery, cardId);
        }

        return null;
    }

    private BotApiMethod<?> handleCardCallback(CallbackQuery callbackQuery, String[] parts) {
        Long cardId = Long.parseLong(parts[1]);
        String action = parts.length > 2 ? parts[2] : "";

        return switch (action) {
            case "edit" -> cardEditManager.showCardEditMenu(callbackQuery, cardId);
            case "delete" -> cardDetailManager.confirmCardDelete(callbackQuery, cardId);
            case "" -> cardDetailManager.showCardDetails(callbackQuery, cardId);
            default -> null;
        };
    }

    private void cleanupManagers(Long chatId) {
        cardCreationManager.cleanup(chatId);
        cardEditManager.cleanup(chatId);
    }
}