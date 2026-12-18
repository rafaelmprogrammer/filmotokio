package pt.filmotokio.core.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Score;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.repository.ScoreRepository;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreServiceTest {

    @Mock
    private ScoreRepository scoreRepository;

    @InjectMocks
    private ScoreService scoreService;

    private final User user = new User();
    private final Film film = new Film();

    @Test
    void rateSavesScoreWithUserAndFilm() {
        when(scoreRepository.existsByUserAndFilm(user, film)).thenReturn(false);
        when(scoreRepository.save(any(Score.class))).thenAnswer(inv -> inv.getArgument(0));

        scoreService.rate(user, film, 4);

        ArgumentCaptor<Score> captor = ArgumentCaptor.forClass(Score.class);
        verify(scoreRepository).save(captor.capture());
        assertThat(captor.getValue().getValue()).isEqualTo(4);
        assertThat(captor.getValue().getUser()).isSameAs(user);
        assertThat(captor.getValue().getFilm()).isSameAs(film);
    }

    @Test
    void rateRejectsSecondScoreFromSameUser() {
        when(scoreRepository.existsByUserAndFilm(user, film)).thenReturn(true);

        assertThatThrownBy(() -> scoreService.rate(user, film, 3))
                .isInstanceOf(IllegalStateException.class);
        verify(scoreRepository, never()).save(any());
    }

    @Test
    void rateRejectsValuesOutsideOneToFive() {
        assertThatThrownBy(() -> scoreService.rate(user, film, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> scoreService.rate(user, film, 6)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> scoreService.rate(user, film, null)).isInstanceOf(IllegalArgumentException.class);
        verify(scoreRepository, never()).save(any());
    }

    @Test
    void averageIsZeroWithoutScores() {
        when(scoreRepository.findByFilm(film)).thenReturn(Collections.emptyList());

        assertThat(scoreService.averageScore(film)).isZero();
    }

    @Test
    void averageOfScores() {
        when(scoreRepository.findByFilm(film)).thenReturn(Arrays.asList(score(5), score(4), score(2)));

        assertThat(scoreService.averageScore(film)).isEqualTo(11.0 / 3);
    }

    private Score score(int value) {
        Score s = new Score();
        s.setValue(value);
        return s;
    }
}
