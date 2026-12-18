package pt.filmotokio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.filmotokio.core.model.User;

import java.util.Optional;

/**
 * Repositório de User. Os métodos são todos gerados automaticamente pelo
 * Spring Data JPA a partir do nome (nenhum tem implementação manual):
 * findByUsername é usado no login (UserDetailsServiceImpl) e no registo;
 * existsByUsername/existsByEmail evitam duplicados no registo (UserService).
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}