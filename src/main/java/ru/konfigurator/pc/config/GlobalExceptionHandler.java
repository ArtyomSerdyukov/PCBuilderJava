package ru.konfigurator.pc.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public String handleResponseStatus(ResponseStatusException exception,
                                       HttpServletResponse response,
                                       Model model) {
        int status = exception.getStatusCode().value();
        response.setStatus(status);
        model.addAttribute("status", status);
        model.addAttribute("title", title(status));
        model.addAttribute("message", exception.getReason() != null
                ? exception.getReason()
                : "Не удалось выполнить запрос");
        return "error";
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String handleBadRequest(RuntimeException exception,
                                   HttpServletResponse response,
                                   Model model) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("status", 400);
        model.addAttribute("title", "Некорректный запрос");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    private String title(int status) {
        HttpStatus resolved = HttpStatus.resolve(status);
        if (resolved == null) {
            return "Ошибка";
        }
        return switch (resolved) {
            case BAD_REQUEST -> "Некорректный запрос";
            case UNAUTHORIZED -> "Требуется вход";
            case FORBIDDEN -> "Доступ запрещён";
            case NOT_FOUND -> "Страница не найдена";
            case METHOD_NOT_ALLOWED -> "Метод не поддерживается";
            case INTERNAL_SERVER_ERROR -> "Ошибка сервера";
            default -> "Ошибка " + status;
        };
    }
}
