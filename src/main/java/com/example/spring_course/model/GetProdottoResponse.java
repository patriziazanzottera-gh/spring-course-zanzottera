package com.example.spring_course.model;

import com.example.spring_course.repository.model.ProdottoEntity;
import com.example.spring_course.repository.model.RigaOrdineEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GetProdottoResponse {

    private Long id;
    private String codice;
    private String nome;
    private String descrizione;
    private Double prezzo;
    private Boolean disponibile;

    public GetProdottoResponse(RigaOrdineEntity rigaOrdine) {
        id = rigaOrdine.getProdotto().getId();
        codice = rigaOrdine.getProdotto().getCodice();
        nome = rigaOrdine.getProdotto().getNome();
        descrizione = rigaOrdine.getProdotto().getDescrizione();
        prezzo = rigaOrdine.getProdotto().getPrezzo();
        disponibile = rigaOrdine.getProdotto().getDisponibile();
    }
}
