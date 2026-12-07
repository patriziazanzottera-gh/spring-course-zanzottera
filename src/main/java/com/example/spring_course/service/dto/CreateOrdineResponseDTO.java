package com.example.spring_course.service.dto;

import com.example.spring_course.repository.model.Stato;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrdineResponseDTO {

    private Long id;
    private String codiceOrdine;
    private Double totale;
    private Stato stato;
    private LocalDateTime dataOrdine;
    private List<GetProdottoResponseDTO> prodotti;
    private GetClienteResponseDTO cliente;
}