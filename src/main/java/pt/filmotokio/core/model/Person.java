package pt.filmotokio.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * Qualquer pessoa envolvida na produção de um filme (ator, realizador,
 * guionista, músico ou fotógrafo), diferenciada pelo campo "type".
 * Criada através de new-person.html, e depois associada a filmes
 * em new-film.html.
 */
@Entity
@Table(name = "persons")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String surname;

    // EnumType.STRING (em vez de ORDINAL, o padrão): grava o nome do
    // enum como texto na BD (ex.: "ACTOR"), não um número — mais legível
    // diretamente na base de dados, e mais seguro se a ordem dos valores
    // do enum mudar no futuro (ORDINAL quebraria dados já gravados).
    @Enumerated(EnumType.STRING)
    private TypePersonEnum type;
}