package pt.filmotokio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.filmotokio.core.model.Person;

/**
 * Sem métodos customizados: findAll, findById, findAllById e save,
 * herdados de JpaRepository, são suficientes para tudo o que
 * PersonService precisa (a filtragem por tipo é feita em memória,
 * em PersonService.findByType).
 */
public interface PersonRepository extends JpaRepository<Person, Long> {
}