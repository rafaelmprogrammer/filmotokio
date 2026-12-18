package pt.filmotokio.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pt.filmotokio.TestData;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Person;
import pt.filmotokio.core.model.TypePersonEnum;
import pt.filmotokio.core.repository.FilmRepository;
import pt.filmotokio.core.repository.PersonRepository;
import pt.filmotokio.core.repository.RoleRepository;
import pt.filmotokio.core.repository.ScoreRepository;
import pt.filmotokio.core.repository.UserRepository;

import javax.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Testa a aplicação web: pontuação única por utilizador, permissões de
 * administrador e edição/remoção de filmes e pessoas (melhorias feitas
 * depois da avaliação).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FilmWebIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private FilmRepository filmRepository;
    @Autowired private PersonRepository personRepository;
    @Autowired private ScoreRepository scoreRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EntityManager entityManager;

    private Film film;

    @BeforeEach
    void setUp() {
        TestData.user(userRepository, roleRepository, passwordEncoder, "ana", "secret123", "USER");
        film = TestData.film(filmRepository, "Matrix", 1999);
    }

    @Test
    void userCanScoreAFilmOnlyOnce() throws Exception {
        mockMvc.perform(post("/film/{id}/score", film.getId()).param("value", "5")
                        .with(user("ana").roles("USER")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("scoreSuccess"));

        mockMvc.perform(post("/film/{id}/score", film.getId()).param("value", "1")
                        .with(user("ana").roles("USER")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("scoreError"));

        assertThat(scoreRepository.findByFilm(film)).hasSize(1)
                .first().extracting("value").isEqualTo(5);

        mockMvc.perform(get("/film/{id}", film.getId()).with(user("ana").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("film"))
                .andExpect(model().attribute("alreadyScored", true));
    }

    @Test
    void regularUserCannotEditOrDeleteFilms() throws Exception {
        mockMvc.perform(get("/film/{id}/edit", film.getId()).with(user("ana").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/film/{id}/delete", film.getId()).with(user("ana").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(filmRepository.existsById(film.getId())).isTrue();
    }

    @Test
    void adminCanEditAFilm() throws Exception {
        mockMvc.perform(get("/film/{id}/edit", film.getId()).with(user("tokioschool").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("new-film"))
                .andExpect(model().attribute("editing", true));

        mockMvc.perform(post("/film/{id}/edit", film.getId())
                        .param("title", "Matrix Reloaded").param("year", "2003")
                        .param("duration", "138").param("synopsis", "Nova sinopse.")
                        .with(user("tokioschool").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());

        Film updated = filmRepository.findById(film.getId()).orElseThrow(IllegalStateException::new);
        assertThat(updated.getTitle()).isEqualTo("Matrix Reloaded");
        assertThat(updated.getYear()).isEqualTo(2003);
    }

    @Test
    void adminCanDeleteAFilmWithItsScores() throws Exception {
        mockMvc.perform(post("/film/{id}/score", film.getId()).param("value", "4")
                        .with(user("ana").roles("USER")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        // Começa com o contexto limpo, como num pedido real (o filme é
        // carregado de novo, já com as pontuações associadas)
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/film/{id}/delete", film.getId())
                        .with(user("tokioschool").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        entityManager.flush();

        assertThat(filmRepository.existsById(film.getId())).isFalse();
        assertThat(scoreRepository.count()).isZero();
    }

    @Test
    void personInAFilmCannotBeDeleted() throws Exception {
        Person actor = new Person();
        actor.setName("Keanu");
        actor.setSurname("Reeves");
        actor.setType(TypePersonEnum.ACTOR);
        actor = personRepository.save(actor);
        film.getActors().add(actor);
        filmRepository.save(film);

        mockMvc.perform(post("/person/{id}/delete", actor.getId())
                        .with(user("tokioschool").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));

        assertThat(personRepository.existsById(actor.getId())).isTrue();
    }

    @Test
    void personWithoutFilmsCanBeDeletedByAdmin() throws Exception {
        Person musician = new Person();
        musician.setName("Hans");
        musician.setSurname("Zimmer");
        musician.setType(TypePersonEnum.MUSICO);
        musician = personRepository.save(musician);

        mockMvc.perform(get("/persons").with(user("tokioschool").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("persons"));

        mockMvc.perform(post("/person/{id}/delete", musician.getId())
                        .with(user("tokioschool").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMessage"));

        assertThat(personRepository.existsById(musician.getId())).isFalse();
    }
}
