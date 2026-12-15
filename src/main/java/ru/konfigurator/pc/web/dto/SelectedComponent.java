package ru.konfigurator.pc.web.dto;

import java.math.BigDecimal;

public record SelectedComponent(
        String type,
        Long id,
        String title,
        BigDecimal price,
        String imageUrl,
        String shopUrl,
        String description,
        boolean selected
) {

    public static SelectedComponent missing(String type) {
        return new SelectedComponent(type, null, "Не выбран", BigDecimal.ZERO, "", "", "", false);
    }
}
