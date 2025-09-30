package com.example.my_cashbacks_bot.service.handler;

import com.example.my_cashbacks_bot.service.manager.cards.CardsManager;
import com.example.my_cashbacks_bot.service.manager.feedback.FeedbackManager;
import com.example.my_cashbacks_bot.service.manager.help.HelpManager;
import com.example.my_cashbacks_bot.service.manager.start.StartManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static com.example.my_cashbacks_bot.service.data.CallbackData.*;

@Service
@RequiredArgsConstructor
public class CallbackQueryHandler {
    final HelpManager helpManager;
    final FeedbackManager feedbackManager;
    final StartManager startManager;
    final CardsManager cardsManager;

    public BotApiMethod<?> answer(CallbackQuery callbackQuery, Bot bot) {
        String callbackData = callbackQuery.getData();

        if (callbackData.startsWith(MY_CARDS) || callbackData.startsWith("card") ||
                callbackData.equals(BACK_TO_CARDS) || callbackData.equals(BACK_TO_MAIN)) {
            return cardsManager.answerCallbackQuery(callbackQuery, bot);
        }

        switch (callbackData) {
            case FEEDBACK -> {
                return feedbackManager.answerCallbackQuery(callbackQuery, bot);
            }
            case HELP -> {
                return helpManager.answerCallbackQuery(callbackQuery, bot);
            }
            case BACK -> {
                return startManager.answerCallbackQuery(callbackQuery, bot);
            }
        }
        return null;
    }
}