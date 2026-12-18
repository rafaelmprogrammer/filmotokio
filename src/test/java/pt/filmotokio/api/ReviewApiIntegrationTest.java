package pt.filmotokio.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pt.filmotokio.TestData;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.FilmRepository;
import pt.filmotokio.core.repository.RoleRepository;
import pt.filmotokio.core.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa a API REST de ponta a ponta: login com JWT, criação de críticas
 * (incluindo a regra de uma crítica por filme) e listagem por utilizador.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReviewApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private FilmRepository filmRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private User ana;
    private Film film;

    @BeforeEach
    void setUp() {
        ana = TestData.user(userRepository, roleRepository, passwordEncoder, "ana", "secret123", "USER");
        film = TestData.film(filmRepository, "Matrix", 1999);
    }

    @Test
    void loginWithValidCredentialsReturnsToken() throws Exception {
        mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ana\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginWithWrongPasswordIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ana\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingAReviewWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/reviews").contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(film.getId())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reviewIsCreatedOnceAndListedForTheUser() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/reviews").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(reviewJson(film.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("ana"))
                .andExpect(jsonPath("$.filmTitle").value("Matrix"));

        // Segunda crítica do mesmo utilizador para o mesmo filme: recusada
        mockMvc.perform(post("/api/reviews").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(reviewJson(film.getId())))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/users/{id}/reviews", ana.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Great film"));
    }

    @Test
    void reviewForUnknownFilmReturnsNotFound() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/reviews").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(reviewJson(999_999L)))
                .andExpect(status().isNotFound());
    }

    private String login() throws Exception {
        String body = mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ana\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String reviewJson(Long filmId) {
        return "{\"filmId\":" + filmId + ",\"title\":\"Great film\",\"textReview\":\"Really good.\"}";
    }
}
