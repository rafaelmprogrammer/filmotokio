package pt.filmotokio.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pt.filmotokio.api.security.JwtTokenUtil;
import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.model.Person;
import pt.filmotokio.core.model.TypePersonEnum;
import pt.filmotokio.core.model.User;
import pt.filmotokio.core.service.FilmService;
import pt.filmotokio.core.service.PersonService;
import pt.filmotokio.core.service.ReviewService;
import pt.filmotokio.core.service.ScoreService;
import pt.filmotokio.core.service.UserService;
import pt.filmotokio.web.security.UserDetailsServiceImpl;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controlador da aplicação web para tudo relacionado com filmes:
 * criação, edição, remoção, pesquisa, perfil, pontuação e
 * (indiretamente, através da API) críticas.
 */
@Controller
public class FilmController {

    @Autowired
    private FilmService filmService;

    @Autowired
    private PersonService personService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    // Endereço base da API REST, usado pela "ponte" web → API das críticas.
    // Antes estava fixo em http://localhost:8080; agora acompanha a porta
    // configurada e pode ser alterado por variável de ambiente.
    @Value("${app.api.base-url:http://localhost:${server.port:8080}}")
    private String apiBaseUrl;

    // ===================== Criar filme =====================

    @GetMapping("/new-film")
    public String showForm(Model model) {
        prepareForm(model, new Film(), "/new-film", false);
        return "new-film";
    }

    @PostMapping("/new-film")
    public String processForm(@ModelAttribute("film") Film film,
                               @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
                               @RequestParam(value = "directorId", required = false) Long directorId,
                               @RequestParam(value = "photographerId", required = false) Long photographerId,
                               @RequestParam(value = "actorIds", required = false) List<Long> actorIds,
                               @RequestParam(value = "musicianIds", required = false) List<Long> musicianIds,
                               @RequestParam(value = "screenwriterIds", required = false) List<Long> screenwriterIds,
                               RedirectAttributes redirectAttributes) {
        // directorId/photographerId/actorIds/etc. não vêm ligados
        // automaticamente ao objeto Film via th:field (são relações com
        // Person, não tipos simples) — resolvemos os IDs manualmente aqui.
        applyPeople(film, directorId, photographerId, actorIds, musicianIds, screenwriterIds);
        filmService.save(film, posterFile);
        redirectAttributes.addFlashAttribute("successMessage", "Filme criado com sucesso!");
        return "redirect:/new-film";
    }

    // ===================== Editar e apagar filme (ADMIN) =====================

    @GetMapping("/film/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Film film = findFilm(id);
        prepareForm(model, film, "/film/" + id + "/edit", true);
        return "new-film";
    }

    @PostMapping("/film/{id}/edit")
    public String processEditForm(@PathVariable Long id,
                                   @ModelAttribute("film") Film data,
                                   @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
                                   @RequestParam(value = "directorId", required = false) Long directorId,
                                   @RequestParam(value = "photographerId", required = false) Long photographerId,
                                   @RequestParam(value = "actorIds", required = false) List<Long> actorIds,
                                   @RequestParam(value = "musicianIds", required = false) List<Long> musicianIds,
                                   @RequestParam(value = "screenwriterIds", required = false) List<Long> screenwriterIds,
                                   RedirectAttributes redirectAttributes) {
        // Partimos do filme gravado (e não do objeto do formulário) para
        // manter o que o formulário não mostra: cartaz atual, críticas,
        // pontuações e o estado da migração do processo batch.
        Film film = findFilm(id);
        film.setTitle(data.getTitle());
        film.setYear(data.getYear());
        film.setDuration(data.getDuration());
        film.setSynopsis(data.getSynopsis());
        applyPeople(film, directorId, photographerId, actorIds, musicianIds, screenwriterIds);
        filmService.save(film, posterFile);
        redirectAttributes.addFlashAttribute("successMessage", "Filme atualizado com sucesso!");
        return "redirect:/film/" + id;
    }

    @PostMapping("/film/{id}/delete")
    public String deleteFilm(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Film film = findFilm(id);
        filmService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "O filme \"" + film.getTitle() + "\" foi apagado.");
        return "redirect:/search-film";
    }

    // ===================== Pesquisa e perfil do filme =====================

    @GetMapping("/search-film")
    public String showSearchForm() {
        return "search-film";
    }

    @GetMapping("/searched-film")
    public String search(@RequestParam("title") String title, Model model) {
        List<Film> results = filmService.findByTitleContaining(title);
        model.addAttribute("films", results);
        model.addAttribute("searchedTitle", title);
        return "searched-film";
    }

    @GetMapping("/film/{id}")
    public String viewFilm(@PathVariable Long id, Model model, Authentication authentication) {
        Film film = findFilm(id);
        model.addAttribute("film", film);
        model.addAttribute("reviews", reviewService.findByFilm(film));
        model.addAttribute("averageScore", scoreService.averageScore(film));

        User currentUser = userService.findByUsername(authentication.getName()).orElse(null);
        boolean alreadyScored = currentUser != null && scoreService.userAlreadyScored(currentUser, film);
        boolean alreadyReviewed = currentUser != null && reviewService.userAlreadyReviewed(currentUser, film);
        model.addAttribute("alreadyScored", alreadyScored);
        model.addAttribute("alreadyReviewed", alreadyReviewed);
        return "film";
    }

    // ===================== Pontuação =====================

    /**
     * Melhoria pós-avaliação: a pontuação fica associada ao utilizador e a
     * regra "uma pontuação por utilizador e por filme" é verificada na base
     * de dados (ver Score e ScoreService.rate), em vez de na sessão HTTP.
     */
    @PostMapping("/film/{id}/score")
    public String scoreFilm(@PathVariable Long id,
                             @RequestParam("value") Integer value,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Film film = findFilm(id);
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Utilizador não encontrado."));
        try {
            scoreService.rate(user, film, value);
            redirectAttributes.addFlashAttribute("scoreSuccess", "Obrigado pela tua pontuação!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("scoreError", e.getMessage());
        }
        return "redirect:/film/" + id;
    }

    // ===================== Crítica (através da API) =====================

    /**
     * A criação de críticas é feita pela API (POST /api/reviews), nunca
     * diretamente pela web, tal como exigido no enunciado. Este método é
     * a "ponte": o utilizador já está autenticado por sessão na web, mas
     * a API exige um token JWT — em vez de lhe pedir a password outra vez
     * (que não temos aqui, só a sessão), geramos o token diretamente no
     * servidor a partir da identidade já confirmada, sem passar pelo
     * endpoint /api/login.
     */
    @PostMapping("/film/{id}/review")
    public String createReview(@PathVariable Long id,
                                @RequestParam("title") String title,
                                @RequestParam("textReview") String textReview,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(authentication.getName());
        String token = jwtTokenUtil.generateToken(userDetails);

        Map<String, Object> body = new HashMap<>();
        body.put("filmId", id);
        body.put("title", title);
        body.put("textReview", textReview);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.postForEntity(apiBaseUrl + "/api/reviews", request, Object.class);
            redirectAttributes.addFlashAttribute("reviewSuccess", "Crítica publicada com sucesso!");
        } catch (HttpClientErrorException.Conflict e) {
            redirectAttributes.addFlashAttribute("reviewError", "Já escreveste uma crítica para este filme.");
        } catch (HttpClientErrorException e) {
            redirectAttributes.addFlashAttribute("reviewError", "Não foi possível publicar a crítica.");
        }
        return "redirect:/film/" + id;
    }

    // ===================== Auxiliares =====================

    private Film findFilm(Long id) {
        return filmService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Filme não encontrado: " + id));
    }

    // O mesmo template (new-film.html) serve para criar e para editar
    private void prepareForm(Model model, Film film, String formAction, boolean editing) {
        model.addAttribute("film", film);
        model.addAttribute("formAction", formAction);
        model.addAttribute("editing", editing);
        model.addAttribute("selectedDirectorId", film.getDirector() != null ? film.getDirector().getId() : null);
        model.addAttribute("selectedPhotographerId", film.getPhotographer() != null ? film.getPhotographer().getId() : null);
        model.addAttribute("selectedActorIds", idsOf(film.getActors()));
        model.addAttribute("selectedMusicianIds", idsOf(film.getMusicians()));
        model.addAttribute("selectedScreenwriterIds", idsOf(film.getScreenwriters()));
        model.addAttribute("directors", personService.findByType(TypePersonEnum.DIRECTOR));
        model.addAttribute("photographers", personService.findByType(TypePersonEnum.FOTOGRAFO));
        model.addAttribute("actors", personService.findByType(TypePersonEnum.ACTOR));
        model.addAttribute("musicians", personService.findByType(TypePersonEnum.MUSICO));
        model.addAttribute("screenwriters", personService.findByType(TypePersonEnum.GUIONISTA));
    }

    private void applyPeople(Film film, Long directorId, Long photographerId,
                             List<Long> actorIds, List<Long> musicianIds, List<Long> screenwriterIds) {
        film.setDirector(directorId != null ? personService.findById(directorId).orElse(null) : null);
        film.setPhotographer(photographerId != null ? personService.findById(photographerId).orElse(null) : null);
        film.setActors(toPersonSet(actorIds));
        film.setMusicians(toPersonSet(musicianIds));
        film.setScreenwriters(toPersonSet(screenwriterIds));
    }

    private Set<Person> toPersonSet(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(personService.findAllByIds(ids));
    }

    private Set<Long> idsOf(Collection<Person> people) {
        if (people == null) {
            return new HashSet<>();
        }
        return people.stream().map(Person::getId).collect(Collectors.toSet());
    }
}
