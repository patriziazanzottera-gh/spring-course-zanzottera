package com.example.spring_course.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateProdottoResponseDTO {

    private Long id;
    private String codice;
    private String nome;
    private String descrizione;
    private Double prezzo;
    private Boolean disponibile;
}