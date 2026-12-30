package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final ModelValidator modelValidator;
    private final Map<Long, User> users = new ConcurrentSkipListMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<User> getAll() {
        log.info("Запрошен список всех пользователей");
        return List.copyOf(users.values());
    }

    public User create(User user) {
        modelValidator.validate(user);
        user.useLoginIfNameBlank();
        user.setId(nextId.incrementAndGet());
        users.put(user.getId(), user);
        log.info("Создан пользователь id={}", user.getId());
        return user;
    }

    public User update(User user) {
        modelValidator.validate(user);
        Long id = user.getId();
        if (id == null) {
            throw new ValidationException("Требуется id");
        }
        user.useLoginIfNameBlank();
        if (users.replace(id, user) == null) {
            throw new NotFoundException("Пользователь с id=" + id + " не найден");
        }
        log.info("Обновлён пользователь id={}", id);
        return user;
    }
}
