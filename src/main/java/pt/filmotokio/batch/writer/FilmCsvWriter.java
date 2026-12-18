package pt.filmotokio.batch.writer;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import pt.filmotokio.core.model.Film;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Escreve os filmes migrados num ficheiro CSV (filmes-migrados.csv).
 * Implementa ItemWriter<Film>, a interface que o Spring Batch espera
 * para a fase de escrita de um Step — recebe sempre um lote (chunk)
 * de cada vez, nunca um filme isolado.
 */
@Component
public class FilmCsvWriter implements ItemWriter<Film> {

    @Value("${batch.output.dir:batch-output}")
    private String outputDir;

    @Override
    public void write(List<? extends Film> films) throws Exception {

        Path dir = Paths.get(outputDir);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        Path csvFile = dir.resolve("filmes-migrados.csv");
        boolean fileExists = Files.exists(csvFile);

        // Modo "append" (true): acrescenta ao ficheiro existente em vez de o
        // substituir, para preservar o histórico de execuções anteriores.
        // UTF-8 explícito (em vez de FileWriter, que usaria a codificação
        // por omissão do SO) evita corromper caracteres acentuados.
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(csvFile.toFile(), true),
                StandardCharsets.UTF_8)) {

            if (!fileExists) {
                // BOM (Byte Order Mark): sinaliza explicitamente "isto é UTF-8"
                // para programas como o Excel, que não o detetam automaticamente.
                writer.write('\uFEFF');
                writer.append("id;title;year;duration;synopsis\n");
            }

            for (Film film : films) {
                writer.append(String.valueOf(film.getId())).append(";")
                        .append(safe(film.getTitle())).append(";")
                        .append(String.valueOf(film.getYear())).append(";")
                        .append(String.valueOf(film.getDuration())).append(";")
                        .append(safe(film.getSynopsis())).append("\n");
            }
        }
    }

    // Evita que ponto-e-vírgula ou quebras de linha dentro do texto partam o CSV
    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(";", ",").replace("\n", " ").replace("\r", "");
    }
}