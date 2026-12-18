package pt.filmotokio.core.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Review;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.ReviewRepository;

import java.util.List;

/**
 * Serviço partilhado entre a aplicação web (leitura, ex.: mostrar críticas
 * em film.html) e a API REST (leitura e escrita, ex.: ReviewApiController).
 * A criação de críticas passa sempre pela API — a web nunca chama save()
 * diretamente (ver FilmController.createReview, que usa RestTemplate
 * para chamar a API em vez de gravar diretamente).
 */
@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public List<Review> findByFilm(Film film) {
        return reviewRepository.findByFilm(film);
    }

    public List<Review> findByUser(User user) {
        return reviewRepository.findByUser(user);
    }

    public boolean userAlreadyReviewed(User user, Film film) {
        return reviewRepository.existsByUserAndFilm(user, film);
    }

    public Review save(Review review) {
        return reviewRepository.save(review);
    }
}