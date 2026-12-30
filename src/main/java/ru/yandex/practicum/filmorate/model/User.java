package ru.yandex.practicum.filmorate.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

@Data
public class User {

    private Long id;

    @JsonIgnore
    private Set<Long> friends = new ConcurrentSkipListSet<>();

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(regexp = "(?U)\\S+")
    private String login;

    private String name;

    @NotNull
    @PastOrPresent
    private LocalDate birthday;

    public void useLoginIfNameBlank() {
        if (name == null || name.isBlank()) {
            name = login;
        }
    }
}
