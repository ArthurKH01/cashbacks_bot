package com.example.my_cashbacks_bot.service.handler;

import com.example.my_cashbacks_bot.service.manager.cards.CardsManager;
import com.example.my_cashbacks_bot.service.manager.feedback.FeedbackManager;
import com.example.my_cashbacks_bot.service.manager.help.HelpManager;
import com.example.my_cashbacks_bot.service.manager.profile.ProfileManager;
import com.example.my_cashbacks_bot.service.manager.start.StartManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;

import static com.example.my_cashbacks_bot.service.data.Command.*;

@Service
@RequiredArgsConstructor
public class CommandHandler {
    final HelpManager helpManager;
    final FeedbackManager feedbackManager;
    final StartManager startManager;
    final CardsManager cardsManager;
    final ProfileManager profileManager;

    public BotApiMethod<?> answer(Message message, Bot bot) {
        String command = message.getText();
        return switch (command) {
            case START -> startManager.answerCommand(message, bot);
            case FEEDBACK_COMMAND -> feedbackManager.answerCommand(message, bot);
            case HELP_COMMAND -> helpManager.answerCommand(message, bot);
            case MY_CARDS_COMMAND -> cardsManager.answerCommand(message, bot);
            case PROFILE -> profileManager.answerCommand(message, bot);
            default -> defaultAnswer(message);
        };
    }


    private BotApiMethod<?> defaultAnswer(Message message) {
        return SendMessage.builder()
                .chatId(message.getChatId())
                .text("Данная команда не поддерживается")
                .build();
    }
}
