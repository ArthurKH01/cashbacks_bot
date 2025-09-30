package com.example.my_cashbacks_bot.service.manager.cards;

import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.service.CardService;
import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.factory.KeyboardFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.ArrayList;
import java.util.List;

import static com.example.my_cashbacks_bot.service.data.CallbackData.*;

@Component
@RequiredArgsConstructor
public class CardListManager {
    private final AnswerMethodFactory answerMethodFactory;
    private final KeyboardFactory keyboardFactory;
    private final CardService cardService;

    public BotApiMethod<?> showMyCardsMenu(Long chatId) {
        List<Card> cards = cardService.getUserCards(chatId);
        return cards.isEmpty() ?
                showEmptyCardsMenu(chatId) :
                showCardsList(chatId, cards);
    }

    public BotApiMethod<?> showMyCardsMenu(CallbackQuery callbackQuery) {
        Long chatId = callbackQuery.getMessage().getChatId();
        List<Card> cards = cardService.getUserCards(chatId);
        return cards.isEmpty() ?
                showEmptyCardsMenu(callbackQuery) :
                showCardsList(callbackQuery, cards);
    }

    private BotApiMethod<?> showEmptyCardsMenu(Long chatId) {
        return answerMethodFactory.getSendMessage(
                chatId,
                "💳 *Мои карты*\n\nУ вас пока нет добавленных карт.",
                keyboardFactory.getInlineKeyboard(
                        List.of("➕ Добавить карту", "⬅️ Назад"),
                        List.of(1, 1),
                        List.of(MY_CARDS_ADD, BACK_TO_MAIN)
                )
        );
    }

    private BotApiMethod<?> showEmptyCardsMenu(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "💳 *Мои карты*\n\nУ вас пока нет добавленных карт.",
                keyboardFactory.getInlineKeyboard(
                        List.of("➕ Добавить карту", "⬅️ Назад"),
                        List.of(1, 1),
                        List.of(MY_CARDS_ADD, BACK_TO_MAIN)
                )
        );
    }

    private BotApiMethod<?> showCardsList(Long chatId, List<Card> cards) {
        return answerMethodFactory.getSendMessage(
                chatId,
                "💳 *Мои карты*\n\nВыберите карту для просмотра кэшбэков:",
                createCardsKeyboard(cards)
        );
    }

    private BotApiMethod<?> showCardsList(CallbackQuery callbackQuery, List<Card> cards) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                "💳 *Мои карты*\n\nВыберите карту для просмотра кэшбэков:",
                createCardsKeyboard(cards)
        );
    }

    private InlineKeyboardMarkup createCardsKeyboard(List<Card> cards) {
        List<String> buttonTexts = new ArrayList<>();
        List<String> buttonData = new ArrayList<>();

        for (Card card : cards) {
            buttonTexts.add(card.getDisplayName());
            buttonData.add(CARD + "_" + card.getId());
        }

        buttonTexts.add("➕ Добавить карту");
        buttonTexts.add("⬅️ Назад");

        buttonData.add(MY_CARDS_ADD);
        buttonData.add(BACK_TO_MAIN);

        return keyboardFactory.getInlineKeyboard(
                buttonTexts,
                createButtonConfiguration(cards.size() + 2),
                buttonData
        );
    }

    private List<Integer> createButtonConfiguration(int totalButtons) {
        List<Integer> configuration = new ArrayList<>();
        int remaining = totalButtons;

        while (remaining > 0) {
            configuration.add(remaining >= 2 ? 2 : 1);
            remaining -= configuration.get(configuration.size() - 1);
        }
        return configuration;
    }
}