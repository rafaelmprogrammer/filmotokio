package pt.filmotokio.core.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.filmotokio.core.model.Person;
import pt.filmotokio.core.model.TypePersonEnum;
import pt.filmotokio.core.repository.FilmRepository;
import pt.filmotokio.core.repository.PersonRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PersonService {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private FilmRepository filmRepository;

    public Person save(Person person) {
        return personRepository.save(person);
    }

    public List<Person> findAll() {
        return personRepository.findAll();
    }

    // Lista ordenada por tipo e nome, usada na página de gestão de pessoas
    public List<Person> findAllSorted() {
        return personRepository.findAll().stream()
                .sorted(Comparator.comparing((Person p) -> String.valueOf(p.getType()))
                        .thenComparing(p -> String.valueOf(p.getName()))
                        .thenComparing(p -> String.valueOf(p.getSurname())))
                .collect(Collectors.toList());
    }

    // Precisamos disto para preencher os combos em new-film.html:
    // atores, guionistas e músicos são o mesmo tipo de "Person",
    // apenas filtrados pelo campo 'type'. Filtragem em memória (não
    // uma query específica) porque o volume de dados é pequeno para
    // este projeto — se crescesse muito, valeria a pena um método
    // findByType diretamente no PersonRepository.
    public List<Person> findByType(TypePersonEnum type) {
        return personRepository.findAll().stream()
                .filter(p -> p.getType() == type)
                .collect(Collectors.toList());
    }

    public Optional<Person> findById(Long id) {
        return personRepository.findById(id);
    }

    public List<Person> findAllByIds(List<Long> ids) {
        return personRepository.findAllById(ids);
    }

    // Atualiza os dados de uma pessoa existente (nome, apelido e tipo)
    public Person update(Long id, Person data) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada: " + id));
        person.setName(data.getName());
        person.setSurname(data.getSurname());
        person.setType(data.getType());
        return personRepository.save(person);
    }

    public long countFilms(Person person) {
        return filmRepository.countFilmsWithPerson(person);
    }

    /**
     * Apaga uma pessoa, desde que não esteja associada a nenhum filme.
     * Se estiver, a operação é recusada: primeiro é preciso retirá-la
     * dos filmes (editando-os), para não deixar dados incoerentes.
     *
     * @throws IllegalStateException se a pessoa participar em algum filme
     */
    public void delete(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada: " + id));
        long films = countFilms(person);
        if (films > 0) {
            throw new IllegalStateException("Não é possível apagar: esta pessoa está associada a "
                    + films + (films == 1 ? " filme." : " filmes."));
        }
        personRepository.delete(person);
    }
}
