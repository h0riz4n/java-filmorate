package ru.yandex.practicum.filmorate.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class ValidationHandler {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<List<String>> handleValidation(ValidationException exception) {
        log.warn("Ошибка валидации: {}", exception.getMessage());
        return ResponseEntity.badRequest().body(exception.getErrors());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<List<String>> handleNotFound(NotFoundException exception) {
        log.warn("{}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(List.of(exception.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<List<String>> handleUnreadableBody() {
        log.warn("Тело запроса отсутствует или содержит некорректный JSON");
        return ResponseEntity.badRequest().body(List.of("Проверьте тело запроса и формат полей"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<List<String>> handleException(Exception exception) {
        log.error("Внутренняя ошибка сервера", exception);
        return ResponseEntity.internalServerError().body(List.of("Внутренняя ошибка сервера"));
    }
}
