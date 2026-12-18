package pt.filmotokio.core.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Score;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.ScoreRepository;

import java.util.List;
import java.util.OptionalDouble;

@Service
public class ScoreService {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;

    @Autowired
    private ScoreRepository scoreRepository;

    public List<Score> findByFilm(Film film) {
        return scoreRepository.findByFilm(film);
    }

    public boolean userAlreadyScored(User user, Film film) {
        return scoreRepository.existsByUserAndFilm(user, film);
    }

    /**
     * Regista a pontuação de um utilizador para um filme.
     *
     * @throws IllegalArgumentException se o valor estiver fora de 1-5
     * @throws IllegalStateException    se o utilizador já tiver pontuado o filme
     */
    public Score rate(User user, Film film, Integer value) {
        if (value == null || value < MIN_SCORE || value > MAX_SCORE) {
            throw new IllegalArgumentException("A pontuação tem de estar entre " + MIN_SCORE + " e " + MAX_SCORE + ".");
        }
        if (userAlreadyScored(user, film)) {
            throw new IllegalStateException("Já pontuaste este filme.");
        }
        Score score = new Score();
        score.setValue(value);
        score.setFilm(film);
        score.setUser(user);
        return scoreRepository.save(score);
    }

    // Média das pontuações de um filme, mostrada em film.html (ex.: "4.2 ⭐").
    // Devolve 0.0 se o filme ainda não tiver nenhuma pontuação.
    public double averageScore(Film film) {
        List<Score> scores = findByFilm(film);
        if (scores.isEmpty()) {
            return 0.0;
        }
        OptionalDouble avg = scores.stream()
                .mapToInt(Score::getValue)
                .average();
        return avg.orElse(0.0);
    }
}
