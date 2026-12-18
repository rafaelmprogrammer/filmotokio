package pt.filmotokio.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pt.filmotokio.batch.listener.MigrationDateListener;
import pt.filmotokio.batch.listener.MigrationJobListener;
import pt.filmotokio.batch.reader.FilmItemReader;
import pt.filmotokio.batch.writer.FilmCsvWriter;
import pt.filmotokio.core.model.Film;

/**
 * Define o Job e o Step de migração de filmes para CSV.
 *
 * Modelo chunk-oriented: lê e escreve os filmes em lotes de 10, em vez
 * de um a um — equilibra desempenho (menos transações) com uso de memória.
 */
@Configuration
public class MigrationJobConfig {

    @Autowired
    private JobBuilderFactory jobBuilderFactory;

    @Autowired
    private StepBuilderFactory stepBuilderFactory;

    @Autowired
    private FilmItemReader filmItemReader;

    @Autowired
    private FilmCsvWriter filmCsvWriter;

    @Autowired
    private MigrationDateListener migrationDateListener;

    @Autowired
    private MigrationJobListener migrationJobListener;

    @Bean
    public Step migrationStep() {
        return stepBuilderFactory.get("migrationStep")
                // <Film, Film>: o tipo lido e o tipo escrito são iguais,
                // porque não há transformação (não existe ItemProcessor aqui).
                .<Film, Film>chunk(10)
                .reader(filmItemReader)
                .writer(filmCsvWriter)
                // Listener ao nível do Step: reage a cada lote escrito
                // (marca os filmes como migrados só depois da escrita ter sucesso).
                .listener(migrationDateListener)
                .build();
    }

    @Bean
    public Job migrationJob() {
        return jobBuilderFactory.get("migrationJob")
                // Listener ao nível do Job: reage ao início/fim de toda a execução
                // (regista no log a contagem de filmes antes/depois).
                .listener(migrationJobListener)
                .start(migrationStep())
                .build();
    }
}