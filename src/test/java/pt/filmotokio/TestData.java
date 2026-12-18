package pt.filmotokio;

import org.springframework.security.crypto.password.PasswordEncoder;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.FilmRepository;
import pt.filmotokio.core.repository.RoleRepository;
import pt.filmotokio.core.repository.UserRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/** Pequenos auxiliares para criar dados nos testes de integração. */
public final class TestData {

    private TestData() {
    }

    public static User user(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
                            String username, String password, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setEmail(username + "@test.local");
        user.setActive(true);
        user.setCreationDate(LocalDate.now());
        Set<pt.filmotokio.core.model.Role> set = new HashSet<>();
        set.add(roles.findByName(role).orElseThrow(IllegalStateException::new));
        user.setRoles(set);
        return users.save(user);
    }

    public static Film film(FilmRepository films, String title, int year) {
        Film film = new Film();
        film.setTitle(title);
        film.setYear(year);
        film.setDuration(120);
        film.setSynopsis("Sinopse de teste.");
        return films.save(film);
    }
}
