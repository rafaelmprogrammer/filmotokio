package pt.filmotokio.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Disponibiliza o RestTemplate como bean, para o FilmController conseguir
 * chamar a API REST (POST /api/reviews) a partir do servidor, sem
 * precisar de instanciar um cliente HTTP manualmente.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}