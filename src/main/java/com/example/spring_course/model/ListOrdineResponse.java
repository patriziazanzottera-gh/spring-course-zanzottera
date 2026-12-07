package com.example.spring_course.model;

import com.example.spring_course.repository.model.OrdineEntity;
import com.example.spring_course.repository.model.Stato;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ListOrdineResponse {

    private Long id;
    private String codiceOrdine;
    private LocalDateTime dataOrdine;
    private Double totale;
    private Stato stato;
    private List<GetProdottoResponse> prodotti;
    private GetClienteResponse cliente;

    public ListOrdineResponse(OrdineEntity ordineEntity, HttpStatus httpStatusPar) {

        this.id=ordineEntity.getId();
        this.codiceOrdine = ordineEntity.getCodiceOrdine();
        this.totale = ordineEntity.getTotale();
        this.stato = ordineEntity.getStato();
        this.dataOrdine = ordineEntity.getDataOrdine();
        this.cliente = new GetClienteResponse(ordineEntity.getCliente());

        this.prodotti = ordineEntity.getRigaOrdine()
                .stream()
                .map(rigaOrdine -> new GetProdottoResponse(rigaOrdine))
                .collect(Collectors.toList());
    }
}
