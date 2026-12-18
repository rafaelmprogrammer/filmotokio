package pt.filmotokio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação FilmoTokio.
 *
 * O projeto é um único projeto Maven (conforme orientação do professor),
 * organizado internamente em 4 packages: core (entidades/repositórios/serviços
 * partilhados), web (aplicação Thymeleaf), api (API REST com JWT) e batch
 * (processo agendado de migração).
 *
 * Esta classe fica propositadamente no package "pai" comum (pt.filmotokio),
 * e não em pt.filmotokio.web, porque o Spring Boot só deteta automaticamente
 * componentes (@Service, @Controller, @Repository, etc.) dentro do package
 * onde esta classe se encontra e nos seus subpackages. Se estivesse dentro
 * de "web", os packages "core", "api" e "batch" nunca seriam encontrados.
 */

@SpringBootApplication
public class FilmotokioApplication {

	public static void main(String[] args) {
		SpringApplication.run(FilmotokioApplication.class, args);
	}

}
