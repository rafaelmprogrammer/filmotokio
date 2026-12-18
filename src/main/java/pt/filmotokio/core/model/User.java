package pt.filmotokio.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Utilizador da aplicação. Pode ter um ou mais papéis (Role) — ADMIN ou USER.
 *
 * Os campos "image", "birthDate" e "lastLogin" seguem o modelo de entidade
 * User ensinado no curso; não são atualmente usados por nenhuma
 * funcionalidade do FilmoTokio (não há upload de foto de perfil, data de
 * nascimento no registo, ou registo de último login), mas ficam definidos
 * para fidelidade ao modelo e possível uso futuro.
 */

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    private String name;

    private String surname;

    @Column(unique = true)
    private String email;

    private String image;

    private Date birthDate;

    private LocalDate creationDate;

    private LocalDateTime lastLogin;

    private boolean active;

    // fetch = EAGER: as roles são sempre necessárias imediatamente após
    // carregar um User (ex.: no login, para o Spring Security saber as
    // autorizações), por isso carregá-las já de imediato evita uma
    // segunda consulta à BD (lazy loading) sempre que se acede a getRoles().
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "users_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "'}";
    }
}