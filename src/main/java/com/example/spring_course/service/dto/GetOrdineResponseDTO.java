package com.example.spring_course.service.dto;

import com.example.spring_course.model.GetClienteResponse;
import com.example.spring_course.model.GetProdottoResponse;
import com.example.spring_course.repository.model.Stato;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetOrdineResponseDTO {

    private Long id;
    private String codiceOrdine;
    private Double totale;
    private Stato stato;
    private LocalDateTime dataOrdine;
    private GetClienteResponseDTO cliente;
    private List<GetProdottoResponseDTO> prodotti;

}