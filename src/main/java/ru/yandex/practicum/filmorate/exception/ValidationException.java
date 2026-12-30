package ru.yandex.practicum.filmorate.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final List<String> errors;

    public ValidationException(String message) {
        this(List.of(message));
    }

    public ValidationException(List<String> errors) {
        super(String.join(", ", errors));
        this.errors = List.copyOf(errors);
    }
}
