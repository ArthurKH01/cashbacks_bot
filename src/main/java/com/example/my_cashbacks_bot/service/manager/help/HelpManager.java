package com.example.my_cashbacks_bot.service.manager.help;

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
public class HelpManager extends AbstractManager {
    final AnswerMethodFactory answerMethodFactory;
    final KeyboardFactory keyboardFactory;

    @Override
    public BotApiMethod<?> answerCommand(Message message, Bot bot) {
        return showHelp(message);
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, Bot bot) {
        return showHelp(callbackQuery);
    }

    @Override
    public BotApiMethod<?> answerMessage(Message message, Bot bot) {
        return null;
    }

    private BotApiMethod<?> showHelp(Message message) {
        return answerMethodFactory.getSendMessage(
                message.getChatId(),
                getHelpText(),
                keyboardFactory.getInlineKeyboard(
                        List.of("⬅️ Назад"),
                        List.of(1),
                        List.of(BACK)
                )
        );
    }

    private BotApiMethod<?> showHelp(CallbackQuery callbackQuery) {
        return answerMethodFactory.getEditMessageText(
                callbackQuery,
                getHelpText(),
                keyboardFactory.getInlineKeyboard(
                        List.of("⬅️ Назад"),
                        List.of(1),
                        List.of(BACK)
                )
        );
    }

    private String getHelpText() {
        return """
                ℹ️ *Инструкция по использованию бота*
                
                *Основные функции:*
                💳 *Мои карты* - управление вашими банковскими картами и кэшбэками
                👤 *Профиль* - информация о вашем аккаунте
                
                *Как добавить карту:*
                1. Нажмите "💳 Мои карты"
                2. Выберите "➕ Добавить карту"
                3. Введите название карты (например: Tinkoff Black)
                4. Введите последние 4 цифры карты
                
                *Как настроить кэшбэки:*
                1. Выберите карту из списка
                2. Нажмите "✏️ Изменить кэшбэки"
                3. Введите кэшбэк-категории в формате:
                   Категория: X%
                   Например:
                   Кафе: 5%
                   АЗС: 3%
                   Супермаркеты: 2%
                
                *Формат ввода кэшбэков:*
                - Каждая категория на новой строке
                - Формат: *Название категории: процент%*
                - Процент должен быть числом от 0 до 100
                
                *Управление картами:*
                - 📋 Просмотр текущих кэшбэков
                - ✏️ Редактирование кэшбэков
                - 🗑️ Удаление карты
                
                Для возврата в главное меню используйте кнопку "⬅️ Назад\"""";
    }
}
