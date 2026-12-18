package pt.filmotokio.batch.scheduler;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Agenda a execução automática e periódica do Job de migração,
 * cumprindo o requisito de "usar agendamento cron para definir
 * a frequência de execução".
 */
@Component
public class MigrationScheduler {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job migrationJob;

    // Corre todos os dias à meia-noite. Formato: segundo minuto hora dia mês dia-da-semana
    @Scheduled(cron = "0 0 0 * * *")
    public void runMigrationJob() throws Exception {

        // O Spring Batch recusa correr o mesmo Job duas vezes com exatamente
        // os mesmos parâmetros (considera-o "já completado"). Incluir sempre
        // a hora atual como parâmetro garante que cada execução agendada é
        // tratada como nova, mesmo que não haja filmes por migrar nesse dia.
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        jobLauncher.run(migrationJob, params);
    }
}