package pt.filmotokio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.filmotokio.core.model.Role;

import java.util.Optional;

/**
 * findByName é usado em UserService.saveNewUser para ir buscar a role
 * "USER" ou "ADMIN" ao registar um novo utilizador. Assume que as roles
 * já existem na BD (criadas via script.sql).
 */
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}