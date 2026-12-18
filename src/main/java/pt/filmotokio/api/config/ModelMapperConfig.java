package pt.filmotokio.api.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Disponibiliza o ModelMapper como bean do Spring, para ser injetado
 * onde for preciso converter entidades em DTOs (e vice-versa) na API REST.
 *
 * Usado para cumprir o requisito de "usar DTOs para não expor dados
 * desnecessários" (ex.: a entidade Review nunca é devolvida diretamente
 * ao cliente da API — é sempre convertida para ReviewResponseDTO).
 */

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}