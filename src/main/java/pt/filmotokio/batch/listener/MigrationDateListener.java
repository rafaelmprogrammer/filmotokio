package pt.filmotokio.batch.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ItemWriteListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.service.FilmService;

import java.time.LocalDate;
import java.util.List;

/**
 * Marca cada filme como migrado (migrate = true, dateMigrate = hoje)
 * APENAS depois de a escrita no CSV ter sido concluída com sucesso
 * (afterWrite). Esta ordem evita perda de dados: se a escrita falhar,
 * o filme continua marcado como "por migrar", e será tentado de novo
 * na próxima execução do Job.
 */
@Component
public class MigrationDateListener implements ItemWriteListener<Film> {

    private static final Logger logger = LoggerFactory.getLogger(MigrationDateListener.class);

    @Autowired
    private FilmService filmService;

    @Override
    public void afterWrite(List<? extends Film> films) {
        for (Film film : films) {
            film.setMigrate(true);
            film.setDateMigrate(LocalDate.now());
            filmService.save(film, null);
        }
    }

    @Override
    public void beforeWrite(List<? extends Film> films) {
        // não precisamos de fazer nada antes de escrever
    }

    @Override
    public void onWriteError(Exception exception, List<? extends Film> films) {
        // Cumpre o requisito de "usar logs para identificar o motivo do
        // processo ter falhado" — regista o erro com nível ERROR,
        // incluindo o stacktrace completo para facilitar o diagnóstico.
        logger.error("Erro ao escrever filmes no CSV: {}", exception.getMessage(), exception);
    }
}