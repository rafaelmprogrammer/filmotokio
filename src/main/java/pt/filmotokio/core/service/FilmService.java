package pt.filmotokio.core.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import pt.filmotokio.core.model.Film;
import pt.filmotokio.core.repository.FilmRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FilmService {

    // Pasta fora do classpath onde vamos guardar os cartazes carregados.
    // Fica na raiz do projeto (ao lado da pasta src), não dentro de resources.
    private static final String UPLOAD_DIR = "uploads/posters";

    @Autowired
    private FilmRepository filmRepository;

    // Não usado atualmente por nenhum controller (não há página de
    // "listar todos os filmes"), mas mantido para completude do serviço.
    public List<Film> findAll() {
        return filmRepository.findAll();
    }

    public Optional<Film> findById(Long id) {
        return filmRepository.findById(id);
    }

    public List<Film> findByTitleContaining(String title) {
        return filmRepository.findByTitleContainingIgnoreCase(title);
    }

    public Film save(Film film, MultipartFile posterFile) {
        if (posterFile != null && !posterFile.isEmpty()) {
            String posterPath = storePoster(posterFile);
            film.setPoster(posterPath);
        }
        return filmRepository.save(film);
    }

    /**
     * Apaga um filme. As críticas e pontuações do filme são apagadas em
     * cascata (CascadeType.ALL em Film), e as ligações às pessoas (tabelas
     * film_actors, film_musicians, film_screenwriters) são removidas pelo
     * Hibernate. O cartaz é apagado do disco, se existir.
     */
    public void deleteById(Long id) {
        Film film = filmRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Filme não encontrado: " + id));
        String poster = film.getPoster();
        filmRepository.delete(film);
        deletePosterFile(poster);
    }

    private void deletePosterFile(String posterPath) {
        if (posterPath == null || !posterPath.startsWith("/uploads/posters/")) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(UPLOAD_DIR).resolve(Paths.get(posterPath).getFileName()));
        } catch (IOException e) {
            // Não impede a remoção do filme: no pior caso fica um ficheiro órfão
        }
    }

    /**
     * Grava o ficheiro no disco com um nome único (para não haver colisões
     * entre filmes com cartazes de nomes iguais) e devolve o caminho
     * relativo a guardar na BD.
     *
     * Guarda fora de resources/static porque, quando a app é empacotada
     * como .jar, essa pasta fica compactada dentro do executável e não é
     * possível escrever novos ficheiros lá em tempo de execução.
     */
    private String storePoster(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalName = file.getOriginalFilename();
            String extension = "";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }
            String uniqueName = UUID.randomUUID() + extension;

            Path destination = uploadPath.resolve(uniqueName);
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            // Guardamos na BD só o caminho relativo usado para servir o ficheiro
            return "/uploads/posters/" + uniqueName;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao gravar o cartaz do filme: " + e.getMessage(), e);
        }
    }
}