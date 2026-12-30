package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final ModelValidator modelValidator;
    private final UserStorage userStorage;

    public User getById(long id) {
        return userStorage.getById(id);
    }

    public List<User> getAll() {
        log.info("Запрошен список всех пользователей");
        return userStorage.getAll();
    }

    public User create(User user) {
        modelValidator.validate(user);
        user.useLoginIfNameBlank();
        userStorage.create(user);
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
        userStorage.update(user);
        log.info("Обновлён пользователь id={}", id);
        return user;
    }

    public synchronized void addFriend(long id, long friendId) {
        User user = getById(id);
        User friend = getById(friendId);
        if (id == friendId) {
            throw new ValidationException("Нельзя добавить себя в друзья");
        }
        user.getFriends().add(friendId);
        friend.getFriends().add(id);
        log.debug("Добавлена дружба пользователей {} и {}", id, friendId);
    }

    public synchronized void removeFriend(long id, long friendId) {
        User user = getById(id);
        User friend = getById(friendId);
        user.getFriends().remove(friendId);
        friend.getFriends().remove(id);
        log.debug("Удалена дружба пользователей {} и {}", id, friendId);
    }

    public synchronized List<User> getFriends(long id) {
        return getById(id).getFriends().stream()
                .map(userStorage::getById)
                .toList();
    }

    public synchronized List<User> getCommonFriends(long id, long otherId) {
        User user = getById(id);
        User other = getById(otherId);
        return user.getFriends().stream()
                .filter(other.getFriends()::contains)
                .map(userStorage::getById)
                .toList();
    }
}
