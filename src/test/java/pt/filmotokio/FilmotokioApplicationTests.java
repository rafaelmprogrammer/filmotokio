package pt.filmotokio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pt.filmotokio.core.repository.RoleRepository;
import pt.filmotokio.core.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FilmotokioApplicationTests {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void startupCreatesRolesAndDemoAdmin() {
        assertThat(roleRepository.findByName("ADMIN")).isPresent();
        assertThat(roleRepository.findByName("USER")).isPresent();
        assertThat(userRepository.findByUsername("tokioschool"))
                .hasValueSatisfying(u -> assertThat(u.getRoles())
                        .extracting("name").contains("ADMIN"));
    }
}
