package com.example.spring_course.service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateProdottoRequestDTO {

    private String codice;
    private String nome;
    private String descrizione;
    private Double prezzo;
    private Boolean disponibile;

}
