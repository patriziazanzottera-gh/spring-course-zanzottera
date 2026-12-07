package com.example.spring_course.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class CreateOrdineRequest {

    private Long clienteId;
    private List<ProdottoOrdineRequest> prodotti;
}
