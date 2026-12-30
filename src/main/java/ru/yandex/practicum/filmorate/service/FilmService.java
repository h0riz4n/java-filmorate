package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilmService {
    private final ModelValidator modelValidator;
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    public Film getById(long id) {
        return filmStorage.getById(id);
    }

    public List<Film> getAll() {
        log.info("Запрошен список всех фильмов");
        return filmStorage.getAll();
    }

    public Film create(Film film) {
        modelValidator.validate(film);
        filmStorage.create(film);
        log.info("Добавлен фильм id={}", film.getId());
        return film;
    }

    public Film update(Film film) {
        modelValidator.validate(film);
        Long id = film.getId();
        if (id == null) {
            throw new ValidationException("Требуется id");
        }
        filmStorage.update(film);
        log.info("Обновлён фильм id={}", id);
        return film;
    }

    public void addLike(long id, long userId) {
        Film film = getById(id);
        userStorage.getById(userId);
        if (film.getLikes().add(userId)) {
            log.debug("Пользователь {} поставил лайк фильму {}", userId, id);
        }
    }

    public void removeLike(long id, long userId) {
        Film film = getById(id);
        userStorage.getById(userId);
        if (!film.getLikes().remove(userId)) {
            throw new NotFoundException("Лайк пользователя " + userId + " для фильма " + id + " не найден");
        }
        log.debug("Пользователь {} удалил лайк фильма {}", userId, id);
    }

    public List<Film> getPopular(int count) {
        if (count < 0) {
            throw new ValidationException("Количество фильмов не может быть отрицательным");
        }
        record Rating(Film film, int likes) {}

        return filmStorage.getAll().stream()
                .map(film -> new Rating(film, film.getLikes().size()))
                .sorted(Comparator.comparingInt(Rating::likes).reversed()
                        .thenComparing(rating -> rating.film().getId()))
                .limit(count)
                .map(Rating::film)
                .toList();
    }
}
