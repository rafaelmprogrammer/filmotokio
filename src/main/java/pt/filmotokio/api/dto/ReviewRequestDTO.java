package pt.filmotokio.api.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * Dados que o cliente envia para criar uma crítica (POST /api/reviews).
 * Não inclui campos como "user" ou "date" — são determinados pelo servidor
 * (o utilizador vem do token JWT, a data é a data atual).
 */
@Getter
@Setter
public class ReviewRequestDTO {

    private Long filmId;
    private String title;
    private String textReview;
}