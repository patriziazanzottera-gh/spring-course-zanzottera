package com.example.spring_course.service.dto;

import com.example.spring_course.repository.model.OrdineEntity;
import com.example.spring_course.repository.model.ProdottoEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
@AllArgsConstructor
@Data
public class RigaOrdineDTO {


    private String nomeProdotto;
    private Integer quantita;
    private Double prezzoUnitario;
    private Double totaleRiga;

    public RigaOrdineDTO(String nomeProdotto, Integer quantita, Double prezzoUnitario) {

        this.nomeProdotto = nomeProdotto;
        this.quantita = quantita;
        this.prezzoUnitario = prezzoUnitario;
    }
}
