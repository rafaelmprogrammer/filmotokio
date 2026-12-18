package pt.filmotokio.web.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import pt.filmotokio.core.model.Role;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.UserRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementação do UserDetailsService do Spring Security — vai buscar um
 * User à base de dados e converte-o num formato que o Spring Security
 * entende, incluindo as suas roles.
 *
 * Apesar de viver no package "web", esta classe é reutilizada também pela
 * autenticação JWT da API (ApiSecurityConfig, AuthApiController,
 * JwtRequestFilter) e pela geração de tokens a partir da sessão web
 * (FilmController.createReview) — evita duplicar a lógica de validação
 * de utilizadores entre os dois mundos (sessão e JWT).
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilizador não encontrado: " + username));

        List<GrantedAuthority> authorities = mapRolesToAuthorities(user.getRoles());

        // Nome completo (não importado) de propósito: a nossa entidade
        // também se chama "User" (pt.filmotokio.core.model.User) — importar
        // as duas ao mesmo tempo causaria conflito de nomes.
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isActive(),   // enabled
                true,               // accountNonExpired
                true,               // credentialsNonExpired
                true,               // accountNonLocked
                authorities);
    }

    // Converte as Role da BD (ex.: "ADMIN") em GrantedAuthority no formato
    // "ROLE_ADMIN" — é essa a convenção que o Spring Security exige
    // internamente para hasRole("ADMIN") / sec:authorize="hasRole('ADMIN')".
    private List<GrantedAuthority> mapRolesToAuthorities(Set<Role> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toList());
    }
}