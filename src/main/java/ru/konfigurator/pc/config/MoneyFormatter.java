package ru.konfigurator.pc.config;

import org.springframework.stereotype.Component;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats prices with Russian grouping (for example {@code 39 999 ₽}).
 * Thymeleaf's {@code #numbers.formatInteger} can only use a fixed separator,
 * so the store exposes this helper as a model attribute named {@code money}.
 */
@Component
public class MoneyFormatter {

    private static final Locale RU = Locale.forLanguageTag("ru-RU");

    public String format(Number value) {
        if (value == null) {
            return "";
        }
        return NumberFormat.getIntegerInstance(RU).format(value);
    }
}
