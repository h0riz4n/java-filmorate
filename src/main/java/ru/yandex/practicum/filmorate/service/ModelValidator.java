package ru.yandex.practicum.filmorate.service;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ModelValidator {
    private final Validator validator;

    public void validate(Object model) {
        List<String> errors = validator.validate(model).stream()
            .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
            .sorted()
            .toList();
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
