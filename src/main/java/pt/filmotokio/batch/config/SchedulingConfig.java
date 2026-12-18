package pt.filmotokio.batch.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ativa o suporte a @Scheduled em toda a aplicação — sem esta anotação,
 * o @Scheduled(cron = ...) do MigrationScheduler seria simplesmente
 * ignorado, e o Job de migração nunca correria automaticamente.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}