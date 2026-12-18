package pt.filmotokio.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

/**
 * Pontuação (1-5) dada por um utilizador a um filme.
 *
 * Versão entregue na escola: sem campo "user", seguindo o diagrama de
 * domínio do enunciado; a regra "uma pontuação por utilizador e por filme"
 * era controlada pela sessão HTTP, o que não era robusto (bastava outra
 * sessão para voltar a pontuar).
 *
 * Melhoria pós-avaliação: Score passa a ter o utilizador que pontuou, e a
 * restrição única (user_id, film_id) garante a regra na própria base de
 * dados. As pontuações antigas, sem utilizador, continuam válidas e contam
 * para a média (o MySQL aceita vários NULL numa coluna com restrição única).
 */
@Entity
@Table(name = "scores",
       uniqueConstraints = @UniqueConstraint(name = "uk_scores_user_film",
                                             columnNames = {"user_id", "film_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer value;

    @ManyToOne
    @JoinColumn(name = "film_id")
    private Film film;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
