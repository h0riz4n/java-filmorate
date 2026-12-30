package ru.yandex.practicum.filmorate;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelValidationTest {
    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private final Validator validator = FACTORY.getValidator();

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @Test
    void filmLimits() {
        Film film = new Film();
        film.setName("Премьера");
        film.setDescription("а".repeat(200));
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1);
        assertTrue(validator.validate(film).isEmpty());

        film.setReleaseDate(film.getReleaseDate().minusDays(1));
        assertFalse(validator.validate(film).isEmpty());
        assertFalse(validator.validateValue(Film.class, "description", "а".repeat(201)).isEmpty());
        assertFalse(validator.validateValue(Film.class, "duration", 0).isEmpty());
        assertFalse(validator.validateValue(Film.class, "duration", -1).isEmpty());
    }

    @Test
    void birthdayLimit() {
        LocalDate today = LocalDate.now();
        assertTrue(validator.validateValue(User.class, "birthday", today).isEmpty());
        assertFalse(validator.validateValue(User.class, "birthday", today.plusDays(1)).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "user name", "user\tname"})
    void invalidLogin(String login) {
        assertFalse(validator.validateValue(User.class, "login", login).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "mail", "mail@"})
    void invalidEmail(String email) {
        assertFalse(validator.validateValue(User.class, "email", email).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void missingFilmName(String name) {
        assertFalse(validator.validateValue(Film.class, "name", name).isEmpty());
    }
}
