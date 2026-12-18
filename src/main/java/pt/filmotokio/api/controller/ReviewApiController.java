package pt.filmotokio.api.controller;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.filmotokio.api.dto.ReviewRequestDTO;
import pt.filmotokio.api.dto.ReviewResponseDTO;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Review;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.service.FilmService;
import pt.filmotokio.core.service.ReviewService;
import pt.filmotokio.core.service.UserService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Endpoints da API relacionados com críticas (Review).
 * Ambos exigem um token JWT válido (protegidos por ApiSecurityConfig).
 */
@RestController
@RequestMapping("/api")
public class ReviewApiController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private FilmService filmService;

    @Autowired
    private UserService userService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/reviews")
    public ResponseEntity<?> createReview(@RequestBody ReviewRequestDTO dto, Authentication authentication) {

        // O utilizador vem do token JWT (authentication.getName()), nunca do
        // corpo do pedido — evita que alguém finja ser outra pessoa.
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Utilizador não encontrado."));

        Film film = filmService.findById(dto.getFilmId())
                .orElseThrow(() -> new IllegalArgumentException("Filme não encontrado."));

        // Regra de negócio: um utilizador só pode escrever uma crítica por filme.
        if (reviewService.userAlreadyReviewed(user, film)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Já escreveste uma crítica para este filme.");
        }

        Review review = new Review();
        review.setTitle(dto.getTitle());
        review.setTextReview(dto.getTextReview());
        review.setUser(user);
        review.setFilm(film);
        review.setDate(LocalDate.now());

        Review saved = reviewService.save(review);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(saved));
    }

    @GetMapping("/users/{id}/reviews")
    public ResponseEntity<List<ReviewResponseDTO>> getReviewsByUser(@PathVariable Long id) {

        User user = userService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilizador não encontrado."));

        List<ReviewResponseDTO> reviews = reviewService.findByUser(user).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(reviews);
    }

    // Converte a entidade Review no DTO de resposta, para nunca expor
    // diretamente o objeto User (com a password) nem o objeto Film inteiro.
    private ReviewResponseDTO toResponseDTO(Review review) {
        ReviewResponseDTO dto = modelMapper.map(review, ReviewResponseDTO.class);
        dto.setUsername(review.getUser().getUsername());
        dto.setFilmTitle(review.getFilm().getTitle());
        return dto;
    }
}