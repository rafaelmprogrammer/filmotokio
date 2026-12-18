package pt.filmotokio.core.model;

/**
 * Os diferentes tipos de "Person" que podem estar associados a um Film
 * (realizador, fotógrafo, atores, guionistas, músicos). Usado para
 * filtrar os combos em new-film.html (ex.: só mostrar realizadores
 * no combo de "Realizador").
 */
public enum TypePersonEnum {
    GUIONISTA,
    MUSICO,
    FOTOGRAFO,
    ACTOR,
    DIRECTOR
}