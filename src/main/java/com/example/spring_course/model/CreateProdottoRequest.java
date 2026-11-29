package com.example.spring_course.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class CreateProdottoRequest {

    @NotNull(message = "Il codice del prodotto deve essere valorizzato")
    private String codice;

    @NotNull(message = "Il nome del prodotto deve essere valorizzato")
    private String nome;

    private String descrizione;

    @NotNull(message = "Il prezze del prodotto deve essere valorizzato")
    @Positive(message = "Il prezze del prodotto deve essere maggiore di zero")
    private Double prezzo;

    @NotNull
    private Boolean disponibile;

}
