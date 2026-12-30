package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ControllerTest {
    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/films", "/users"})
    void rejectMissingBodyAndFields(String path) throws Exception {
        mvc.perform(post(path)).andExpect(status().isBadRequest());
        mvc.perform(put(path)).andExpect(status().isBadRequest());
        mvc.perform(post(path).contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertInstanceOf(ValidationException.class, result.getResolvedException()))
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test
    void rejectUpdateWithoutId() throws Exception {
        String user = """
                {"login":"alex","email":"a@example.org","birthday":"2000-01-01"}
                """;
        mvc.perform(put("/users").contentType(APPLICATION_JSON).content(user))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0]").value("Требуется id"));
    }

    @Test
    void createUpdateAndListFilms() throws Exception {
        String film = """
                {"id":%d,"name":"Film","description":"","releaseDate":"1895-12-28","duration":%d}
                """;
        mvc.perform(post("/films").contentType(APPLICATION_JSON).content(film.formatted(99, 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
        mvc.perform(put("/films").contentType(APPLICATION_JSON).content(film.formatted(1, 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duration").value(2));
        mvc.perform(get("/films")).andExpect(jsonPath("$[0].duration").value(2));
    }

    @Test
    void defaultNameAndRejectUnknownUser() throws Exception {
        String user = """
                {"id":99,"login":"alex","email":"a@example.org","birthday":"2000-01-01","name":" "}
                """;
        mvc.perform(put("/users").contentType(APPLICATION_JSON).content(user))
                .andExpect(status().isNotFound());
        mvc.perform(post("/users").contentType(APPLICATION_JSON).content(user))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("alex"));
        mvc.perform(get("/users")).andExpect(jsonPath("$[0].login").value("alex"));
    }
}
