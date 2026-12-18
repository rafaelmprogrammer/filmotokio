package pt.filmotokio.batch.config;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.context.annotation.Configuration;

/**
 * Ativa a infraestrutura interna do Spring Batch (JobRepository, JobLauncher).
 * Sem @EnableBatchProcessing, o Spring Batch não cria estes beans, mesmo
 * com a dependência spring-boot-starter-batch no pom.xml.
 *
 * O Job e o Step propriamente ditos estão definidos em MigrationJobConfig.
 */
@Configuration
@EnableBatchProcessing
public class BatchConfig {
}