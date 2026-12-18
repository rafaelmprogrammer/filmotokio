package pt.filmotokio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Score;
import pt.filmotokio.core.model.User;

import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    // Usado por ScoreService.averageScore() para calcular a média de um filme
    List<Score> findByFilm(Film film);

    // Garante a regra "um utilizador só pode pontuar um filme uma vez"
    boolean existsByUserAndFilm(User user, Film film);
}
