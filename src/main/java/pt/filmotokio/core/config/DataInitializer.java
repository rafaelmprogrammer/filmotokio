package pt.filmotokio.core.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pt.filmotokio.core.model.Role;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.RoleRepository;
import pt.filmotokio.core.repository.UserRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Melhoria pós-avaliação: cria os dados mínimos para a aplicação funcionar
 * logo à primeira execução — os papéis ADMIN e USER e um administrador de
 * demonstração.
 *
 * Na versão entregue, estes dados vinham de sql/script.sql, que tinha de ser
 * corrido à mão depois de o Hibernate criar as tabelas (a documentação
 * regista que esquecer este passo causava erros no registo). O script
 * continua no projeto, mas deixou de ser obrigatório. Só cria o que falta,
 * por isso pode correr em todos os arranques sem duplicar dados.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.demo-admin.enabled:true}")
    private boolean demoAdminEnabled;

    @Value("${app.demo-admin.username:tokioschool}")
    private String demoAdminUsername;

    @Value("${app.demo-admin.password:tokioschool}")
    private String demoAdminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        Role admin = ensureRole("ADMIN");
        ensureRole("USER");

        if (demoAdminEnabled && !userRepository.existsByUsername(demoAdminUsername)) {
            User user = new User();
            user.setUsername(demoAdminUsername);
            user.setPassword(passwordEncoder.encode(demoAdminPassword));
            user.setEmail(demoAdminUsername + "@filmotokio.local");
            user.setActive(true);
            user.setCreationDate(LocalDate.now());
            Set<Role> roles = new HashSet<>();
            roles.add(admin);
            user.setRoles(roles);
            userRepository.save(user);
            log.info("Administrador de demonstração criado: {}", demoAdminUsername);
        }
    }

    private Role ensureRole(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role role = new Role();
            role.setName(name);
            log.info("Papel criado: {}", name);
            return roleRepository.save(role);
        });
    }
}
