package com.example.spring_course.repository.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Document(collection = "Ordini")
public class OrdineDocument {

    @Id
    private String id;
    private Long ordineId;
    private String codiceOrdine;
    private String username;
    private String operazione;
    private String statoPrecedente;
    private String statoNuovo;
    private String descrizione;
    private LocalDateTime timestamp;

    public OrdineDocument() {
    }
}