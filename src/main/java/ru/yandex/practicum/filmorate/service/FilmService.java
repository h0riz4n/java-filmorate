package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilmService {
    private final ModelValidator modelValidator;
    private final Map<Long, Film> films = new ConcurrentSkipListMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<Film> getAll() {
        log.info("Запрошен список всех фильмов");
        return List.copyOf(films.values());
    }

    public Film create(Film film) {
        modelValidator.validate(film);
        film.setId(nextId.incrementAndGet());
        films.put(film.getId(), film);
        log.info("Добавлен фильм id={}", film.getId());
        return film;
    }

    public Film update(Film film) {
        modelValidator.validate(film);
        Long id = film.getId();
        if (id == null) {
            throw new ValidationException("Требуется id");
        }
        if (films.replace(id, film) == null) {
            throw new NotFoundException("Фильм с id=" + id + " не найден");
        }
        log.info("Обновлён фильм id={}", id);
        return film;
    }
}
