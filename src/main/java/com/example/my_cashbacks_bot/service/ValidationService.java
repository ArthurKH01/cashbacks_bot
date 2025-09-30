package com.example.my_cashbacks_bot.service;

import com.example.my_cashbacks_bot.exception.ValidationException;
import com.example.my_cashbacks_bot.model.Card;
import com.example.my_cashbacks_bot.model.Cashback;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

@Service
public class ValidationService {
    private static final Pattern CARD_NAME_PATTERN = Pattern.compile("^[a-zA-Zа-яА-Я0-9\\s.-]{1,100}$");
    private static final Pattern CARD_DIGITS_PATTERN = Pattern.compile("^\\d{4}$");
    private static final Pattern CASHBACK_PATTERN = Pattern.compile("^(.+?):\\s*(\\d{1,3})%$");

    public void validateCard(String name, String lastFourDigits) {
        validateCardName(name);
        validateCardDigits(lastFourDigits);
    }

    public void validateCardName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new ValidationException("Название карты не может быть пустым");
        }
        if (!CARD_NAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException("Название карты содержит недопустимые символы");
        }
        if (name.length() > 100) {
            throw new ValidationException("Название карты не может быть длиннее 100 символов");
        }
    }

    public void validateCardDigits(String digits) {
        if (!CARD_DIGITS_PATTERN.matcher(digits).matches()) {
            throw new ValidationException("Последние 4 цифры должны быть числом из 4 цифр");
        }
    }

    public void validateCashback(String category, Integer percentage) {
        validateCategory(category);
        validatePercentage(percentage);
    }

    public void validateCashbackText(String text) {
        if (!StringUtils.hasText(text)) {
            return;
        }

        String[] lines = text.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty() && !CASHBACK_PATTERN.matcher(line).matches()) {
                throw new ValidationException("Неверный формат кэшбэков: " + line);
            }
        }
    }

    public void validateCategory(String category) {
        if (!StringUtils.hasText(category)) {
            throw new ValidationException("Категория не может быть пустой");
        }
        if (category.length() > 100) {
            throw new ValidationException("Категория не может быть длиннее 100 символов");
        }
    }

    public void validatePercentage(Integer percentage) {
        if (percentage == null || percentage < 0 || percentage > 100) {
            throw new ValidationException("Процент кэшбэка должен быть от 0 до 100");
        }
    }

    public void validateCardEntity(Card card) {
        if (card == null) {
            throw new ValidationException("Карта не может быть null");
        }
        validateCardName(card.getName());
        validateCardDigits(card.getLastFourDigits());
        if (card.getUser() == null) {
            throw new ValidationException("Карта должна быть привязана к пользователю");
        }
    }

    public void validateCashbackEntity(Cashback cashback) {
        if (cashback == null) {
            throw new ValidationException("Кэшбэк не может быть null");
        }
        validateCategory(cashback.getCategory());
        validatePercentage(cashback.getPercentage());
        if (cashback.getCard() == null) {
            throw new ValidationException("Кэшбэк должен быть привязан к карте");
        }
    }

    public boolean isValidCashbackLine(String line) {
        return CASHBACK_PATTERN.matcher(line.trim()).matches();
    }

    public boolean isValidCashbackFormat(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        String[] lines = text.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty() && !CASHBACK_PATTERN.matcher(line).matches()) {
                return false;
            }
        }
        return true;
    }
}
