package pt.filmotokio.api.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Dados devolvidos pela API ao cliente. "Achata" as relações da entidade
 * Review (username em vez do objeto User completo com a password;
 * filmTitle em vez do objeto Film inteiro), para não expor dados
 * desnecessários ou sensíveis.
 */
@Getter
@Setter
public class ReviewResponseDTO {

    private Long id;
    private String title;
    private String textReview;
    private LocalDate date;
    private String username;
    private String filmTitle;
}