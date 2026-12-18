package pt.filmotokio.core.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.filmotokio.core.model.Person;
import pt.filmotokio.core.model.TypePersonEnum;
import pt.filmotokio.core.repository.FilmRepository;
import pt.filmotokio.core.repository.PersonRepository;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private FilmRepository filmRepository;

    @InjectMocks
    private PersonService personService;

    @Test
    void findByTypeReturnsOnlyThatType() {
        Person actor = person(1L, "Ana", TypePersonEnum.ACTOR);
        Person director = person(2L, "Rui", TypePersonEnum.DIRECTOR);
        when(personRepository.findAll()).thenReturn(Arrays.asList(actor, director));

        assertThat(personService.findByType(TypePersonEnum.ACTOR)).containsExactly(actor);
    }

    @Test
    void updateChangesNameSurnameAndType() {
        Person stored = person(1L, "Ana", TypePersonEnum.ACTOR);
        when(personRepository.findById(1L)).thenReturn(Optional.of(stored));
        when(personRepository.save(any(Person.class))).thenAnswer(inv -> inv.getArgument(0));

        Person data = person(null, "Joana", TypePersonEnum.DIRECTOR);
        data.setSurname("Silva");
        Person updated = personService.update(1L, data);

        assertThat(updated.getName()).isEqualTo("Joana");
        assertThat(updated.getSurname()).isEqualTo("Silva");
        assertThat(updated.getType()).isEqualTo(TypePersonEnum.DIRECTOR);
    }

    @Test
    void deleteIsRefusedWhenPersonIsInAFilm() {
        Person actor = person(1L, "Ana", TypePersonEnum.ACTOR);
        when(personRepository.findById(1L)).thenReturn(Optional.of(actor));
        when(filmRepository.countFilmsWithPerson(actor)).thenReturn(2L);

        assertThatThrownBy(() -> personService.delete(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("2 filmes");
        verify(personRepository, never()).delete(any());
    }

    @Test
    void deleteRemovesPersonWithoutFilms() {
        Person actor = person(1L, "Ana", TypePersonEnum.ACTOR);
        when(personRepository.findById(1L)).thenReturn(Optional.of(actor));
        when(filmRepository.countFilmsWithPerson(actor)).thenReturn(0L);

        personService.delete(1L);

        verify(personRepository).delete(actor);
    }

    private Person person(Long id, String name, TypePersonEnum type) {
        Person p = new Person();
        p.setId(id);
        p.setName(name);
        p.setType(type);
        return p;
    }
}
