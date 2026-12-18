package pt.filmotokio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Review;
import pt.filmotokio.core.model.User;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Usado por GET /api/users/{id}/reviews (listagem por utilizador)
    List<Review> findByUser(User user);

    // Usado em film.html, para mostrar as críticas de um filme
    List<Review> findByFilm(Film film);

    // Garante a regra "um utilizador só pode escrever uma crítica por
    // filme" — verificado antes de criar (API) e para esconder o
    // formulário de crítica já submetida (web)
    boolean existsByUserAndFilm(User user, Film film);
}