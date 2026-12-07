package com.example.spring_course.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ProdottoOrdineRequest {

    private Long prodottoId;
    private int quantita;
}
