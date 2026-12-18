package pt.filmotokio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Person;

import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Long> {

    // Pesquisa parcial e sem distinção entre maiúsculas/minúsculas,
    // usada em search-film.html / searched-film.html
    List<Film> findByTitleContainingIgnoreCase(String title);

    // Usado pelo Processo Batch (FilmItemReader) para saber quais
    // filmes ainda não foram exportados para o CSV
    List<Film> findByMigrateFalse();

    // Número de filmes em que uma pessoa participa (em qualquer papel).
    // Usado antes de apagar uma pessoa, para não deixar filmes com
    // referências partidas.
    @Query("select count(distinct f) from Film f "
         + "left join f.actors a left join f.musicians m left join f.screenwriters s "
         + "where f.director = :person or f.photographer = :person "
         + "or a = :person or m = :person or s = :person")
    long countFilmsWithPerson(@Param("person") Person person);
}
