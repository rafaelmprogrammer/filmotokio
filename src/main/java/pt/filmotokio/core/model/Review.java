package pt.filmotokio.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import java.time.LocalDate;

/**
 * Crítica escrita por um utilizador sobre um filme.
 *
 * Ao contrário de Score, esta entidade TEM um campo "user" — por isso,
 * ao contrário da pontuação, a regra "um utilizador só pode escrever
 * uma crítica por filme" é garantida diretamente por uma consulta à
 * base de dados (ver ReviewRepository.existsByUserAndFilm), não por
 * controlo de sessão.
 *
 * Criada exclusivamente através da API REST (POST /api/reviews),
 * nunca diretamente pela aplicação web, conforme pedido no enunciado.
 */
@Entity
@Table(name = "reviews")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(name = "text_review", length = 2500)
    private String textReview;

    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "film_id")
    private Film film;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}