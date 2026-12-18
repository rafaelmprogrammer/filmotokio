package pt.filmotokio.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Mapeia o URL /uploads/** para a pasta física "uploads/" na raiz do
 * projeto (fora do classpath), onde os cartazes dos filmes são gravados
 * (ver FilmService.storePoster). O prefixo "file:" (em vez de "classpath:",
 * usado para static/) diz ao Spring para ir procurar no sistema de
 * ficheiros real, não dentro do .jar.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}