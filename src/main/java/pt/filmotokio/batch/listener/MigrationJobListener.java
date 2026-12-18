package pt.filmotokio.batch.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import pt.filmotokio.core.repository.FilmRepository;

/**
 * Regista no log, antes e depois de cada execução do Job, quantos filmes
 * há por migrar — permite confirmar que o processamento decorreu como
 * esperado (idealmente, 0 filmes por migrar no final).
 */
@Component
public class MigrationJobListener extends JobExecutionListenerSupport {

    private static final Logger logger = LoggerFactory.getLogger(MigrationJobListener.class);

    @Autowired
    private FilmRepository filmRepository;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        int pending = filmRepository.findByMigrateFalse().size();
        logger.info("[BATCH] Início da migração — filmes por migrar: {}", pending);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        int stillPending = filmRepository.findByMigrateFalse().size();
        logger.info("[BATCH] Fim da migração — filmes ainda por migrar: {} | Estado final: {}",
                stillPending, jobExecution.getStatus());
    }
}