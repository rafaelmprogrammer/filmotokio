package pt.filmotokio.batch.reader;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.repository.FilmRepository;

import java.util.Iterator;
import java.util.List;

/**
 * Lê todos os filmes com migrate = false, um a um, para o Spring Batch.
 * read() é chamado repetidamente até devolver null, que sinaliza ao
 * Spring Batch que os dados acabaram.
 *
 * @StepScope é essencial aqui: sem esta anotação, esta classe seria um
 * singleton (uma única instância para toda a aplicação) e o filmIterator
 * ficaria "gasto" após a primeira execução — nas execuções seguintes do
 * Job (via o agendamento), nunca mais leria nenhum filme, mesmo havendo.
 * Com @StepScope, uma instância nova é criada em cada execução do Step.
 */
@Component
@StepScope
public class FilmItemReader implements ItemReader<Film> {

    @Autowired
    private FilmRepository filmRepository;

    private Iterator<Film> filmIterator;

    @Override
    public Film read() {
        if (filmIterator == null) {
            List<Film> pendingFilms = filmRepository.findByMigrateFalse();
            filmIterator = pendingFilms.iterator();
        }
        return filmIterator.hasNext() ? filmIterator.next() : null;
    }
}