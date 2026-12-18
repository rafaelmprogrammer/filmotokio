package pt.filmotokio.core.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import pt.filmotokio.core.model.Role;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.RoleRepository;
import pt.filmotokio.core.repository.UserRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    // Registo público (via index.html → registo.html): fica sempre USER.
    public User registerAsUser(User user) {
        return saveNewUser(user, "USER");
    }

    // Registo por um ADMIN autenticado (via registo.html com o campo
    // extra de escolha de papel): pode criar outro ADMIN ou USER.
    public User registerWithRole(User user, String roleName) {
        return saveNewUser(user, roleName);
    }

    // Lógica partilhada pelos dois cenários acima, para não duplicar
    // a encriptação da password nem a atribuição de data/estado.
    private User saveNewUser(User user, String roleName) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true);
        user.setCreationDate(LocalDate.now());

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException(
                        "Role '" + roleName + "' não existe na base de dados. " +
                        "Confirma que correste o script.sql."));

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        return userRepository.save(user);
    }
}