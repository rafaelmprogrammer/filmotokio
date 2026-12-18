package pt.filmotokio.core.model;
import lombok.*;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
@Entity
@Table(name = "films")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Film {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    private Integer year;
    private Integer duration;
    @Column(length = 2000)
    private String synopsis;
    private String poster;
    @Column(nullable = false)
    private boolean migrate = false;
    private LocalDate dateMigrate;
    // --- Relações com Person ---
    @ManyToOne
    @JoinColumn(name = "director_id")
    private Person director;
    @ManyToOne
    @JoinColumn(name = "photographer_id")
    private Person photographer;
    @ManyToMany
    @JoinTable(
        name = "film_actors",
        joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private Set<Person> actors = new HashSet<>();
    @ManyToMany
    @JoinTable(
        name = "film_musicians",
        joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private Set<Person> musicians = new HashSet<>();
    @ManyToMany
    @JoinTable(
        name = "film_screenwriters",
        joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private Set<Person> screenwriters = new HashSet<>();
    // --- Relações com Review e Score ---
    @OneToMany(mappedBy = "film", cascade = CascadeType.ALL)
    private Set<Review> reviews = new HashSet<>();
    @OneToMany(mappedBy = "film", cascade = CascadeType.ALL)
    private Set<Score> scores = new HashSet<>();
}