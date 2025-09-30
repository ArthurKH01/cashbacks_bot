package com.example.my_cashbacks_bot.service.manager.feedback;

import com.example.my_cashbacks_bot.service.factory.AnswerMethodFactory;
import com.example.my_cashbacks_bot.service.factory.KeyboardFactory;
import com.example.my_cashbacks_bot.service.manager.AbstractManager;
import com.example.my_cashbacks_bot.telegram.Bot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;

import static com.example.my_cashbacks_bot.service.data.CallbackData.BACK;

@Component
@RequiredArgsConstructor
public class FeedbackManager extends AbstractManager {
    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;

    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot bot) {
        return showFeedback(message);
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        return showFeedback(callbackQuery);
    }

    @Override
    public BotApiMethod<?> answerMessage(Message message, Bot bot) {
        return null;
    }

    private BotApiMethod<?> showFeedback(Message message) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                getFeedbackText(),
                keyboardFactory.getInlineKeyboard(
                        List.of("⬅️ Назад"),
                        List.of(1),
                        List.of(BACK)
                )
        );
    }

    private BotApiMethod<?> showFeedback(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                getFeedbackText(),
                keyboardFactory.getInlineKeyboard(
                        List.of("⬅️ Назад"),
                        List.of(1),
                        List.of(BACK)
                )
        );
    }

    private String getFeedbackText() {
        return """
                📍 *Обратная связь*
                
                Если у вас есть вопросы, предложения или вы обнаружили ошибку в работе бота, пожалуйста, свяжитесь с нами:
                
                *Telegram:* @support_username
                *Email:* support@cashbackbot.com
                *GitHub:* github.com/cashback-bot
                
                Мы всегда рады вашим отзывам и будем стараться улучшать бота для вашего удобства!
                
                *Часто задаваемые вопросы:*
                ❓ *Как добавить несколько карт?*
                - Просто нажмите "➕ Добавить карту" для каждой новой карты
                
                ❓ *Можно ли изменить кэшбэки для нескольких карт сразу?*
                - Пока что кэшбэки настраиваются отдельно для каждой карты
                
                ❓ *Данные сохраняются безопасно?*
                - Да, мы храним только название карты и последние 4 цифры. Полные данные карты не сохраняются.""";
    }
}