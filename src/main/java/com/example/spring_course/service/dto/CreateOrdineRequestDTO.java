package com.example.spring_course.service.dto;


import lombok.Data;
import java.util.List;

@Data
public class CreateOrdineRequestDTO {

    private Long clienteId;
    private List<ProdottoOrdineRequestDTO> prodotti;

}
